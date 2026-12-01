package kz.zkatu.electives.service;

import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.dto.RecommendationRequest;
import kz.zkatu.electives.entity.CourseEntity;
import kz.zkatu.electives.entity.RecommendationHistoryEntity;
import kz.zkatu.electives.entity.UserEntity;
import kz.zkatu.electives.repository.CourseRepository;
import kz.zkatu.electives.repository.RecommendationHistoryRepository;
import kz.zkatu.electives.repository.StudentEnrollmentRepository;
import kz.zkatu.electives.repository.StudentFavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Weighted Multi-Criteria Recommendation Engine:
 * - Institute alignment: 30% (max 30 pts)
 * - Interest tags overlap: 40% (max 40 pts)
 * - Career goal semantic keyword match: 20% (max 20 pts)
 * - Prerequisite readiness: 10% (max 10 pts)
 * Total = 100% deterministic weighted scoring.
 */
@Service
public class AiRecommendationService {

    public static final int WEIGHT_INSTITUTE = 30;
    public static final int WEIGHT_INTERESTS = 40;
    public static final int WEIGHT_CAREER = 20;
    public static final int WEIGHT_READINESS = 10;

    private final CourseRepository courseRepository;
    private final StudentEnrollmentRepository enrollmentRepository;
    private final StudentFavoriteRepository favoriteRepository;
    private final RecommendationHistoryRepository historyRepository;

    public AiRecommendationService(CourseRepository courseRepository,
                                   StudentEnrollmentRepository enrollmentRepository,
                                   StudentFavoriteRepository favoriteRepository,
                                   RecommendationHistoryRepository historyRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.favoriteRepository = favoriteRepository;
        this.historyRepository = historyRepository;
    }

    public List<CourseDto> getAllCoursesForUser(UserEntity user) {
        Set<String> completed = user != null ? user.getCompletedCourseSet() : Set.of();
        Set<String> enrolledCodes = user != null
                ? enrollmentRepository.findByUserIdOrderBySelectedAtAsc(user.getId()).stream()
                    .map(e -> e.getCourse().getCode()).collect(Collectors.toSet())
                : Set.of();
        Set<String> favoriteCodes = user != null
                ? favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                    .map(f -> f.getCourse().getCode()).collect(Collectors.toSet())
                : Set.of();

        return courseRepository.findAll().stream()
                .map(c -> mapToDto(c, completed, enrolledCodes, favoriteCodes))
                .toList();
    }

    @Transactional
    public List<CourseDto> recommendAndSaveHistory(UserEntity user, RecommendationRequest req) {
        List<String> userInterests = req.getInterests() != null
                ? req.getInterests().stream().map(String::toLowerCase).toList()
                : List.of();
        String goal = req.getCareerGoal() != null ? req.getCareerGoal().trim().toLowerCase() : "";
        String inst = req.getInstitute() != null ? req.getInstitute().trim() : "";
        String lang = req.getLang() != null ? req.getLang().toLowerCase() : "kk";

        Set<String> completed = user != null ? user.getCompletedCourseSet() : Set.of();
        Set<String> enrolledCodes = user != null
                ? enrollmentRepository.findByUserIdOrderBySelectedAtAsc(user.getId()).stream()
                    .map(e -> e.getCourse().getCode()).collect(Collectors.toSet())
                : Set.of();
        Set<String> favoriteCodes = user != null
                ? favoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                    .map(f -> f.getCourse().getCode()).collect(Collectors.toSet())
                : Set.of();

        List<CourseDto> ranked = courseRepository.findAll().stream().map(course -> {
            CourseDto dto = mapToDto(course, completed, enrolledCodes, favoriteCodes);

            // 1. Institute Weight (30%)
            int instScore = 0;
            if (!inst.isEmpty() && course.getInstitute().equalsIgnoreCase(inst)) {
                instScore = WEIGHT_INSTITUTE;
            } else if (inst.isEmpty()) {
                instScore = WEIGHT_INSTITUTE / 2;
            }

            // 2. Interests Weight (40%)
            int interestScore = 0;
            List<String> courseTags = course.getTagList();
            if (!userInterests.isEmpty() && !courseTags.isEmpty()) {
                long matched = courseTags.stream().filter(userInterests::contains).count();
                double ratio = Math.min(1.0, (double) matched / Math.min(userInterests.size(), courseTags.size()));
                interestScore = (int) Math.round(ratio * WEIGHT_INTERESTS);
            }

            // 3. Career Goal Weight (20%)
            int careerScore = 0;
            if (!goal.isBlank()) {
                String haystack = (course.getTitleKk() + " " + course.getTitleRu() + " " + course.getTitleEn()
                        + " " + course.getCareerOutcome() + " " + course.getDescriptionEn()).toLowerCase();
                String[] words = goal.split("\\s+");
                long hits = Arrays.stream(words)
                        .filter(w -> w.length() >= 3 && haystack.contains(w))
                        .count();
                if (hits > 0) {
                    careerScore = (int) Math.min(WEIGHT_CAREER, hits * 10);
                }
            }

            // 4. Prerequisite Readiness Weight (10%)
            int readinessScore = dto.isPrerequisiteMet() ? WEIGHT_READINESS : 0;

            int totalScore = Math.min(100, instScore + interestScore + careerScore + readinessScore);

            dto.setInstituteWeightScore(instScore);
            dto.setInterestWeightScore(interestScore);
            dto.setCareerWeightScore(careerScore);
            dto.setReadinessWeightScore(readinessScore);
            dto.setMatchScore(totalScore);
            dto.setAiReason(buildLocalizedReason(lang, instScore, interestScore, careerScore, readinessScore, course.getPrerequisiteCode()));
            return dto;
        })
        .sorted(Comparator.comparingInt(CourseDto::getMatchScore).reversed())
        .toList();

        if (user != null && !ranked.isEmpty() && "ROLE_STUDENT".equals(user.getRole())) {
            RecommendationHistoryEntity history = new RecommendationHistoryEntity();
            history.setUser(user);
            history.setInstitute(inst.isEmpty() ? "ALL" : inst);
            history.setInterests(String.join(",", userInterests));
            history.setCareerGoal(goal);
            history.setTopCourseCode(ranked.get(0).getCode());
            history.setTopMatchScore(ranked.get(0).getMatchScore());
            historyRepository.save(history);
        }

        return ranked;
    }

    private String buildLocalizedReason(String lang, int inst, int inter, int career, int ready, String prereq) {
        if ("ru".equals(lang)) {
            return String.format("Взвешенный анализ: Институт %d/30%%, Интересы %d/40%%, Карьера %d/20%%, Пререквизиты %d/10%%.",
                    inst, inter, career, ready);
        }
        if ("en".equals(lang)) {
            return String.format("Weighted breakdown: Institute %d/30%%, Interests %d/40%%, Career %d/20%%, Prerequisites %d/10%%.",
                    inst, inter, career, ready);
        }
        return String.format("Салмақты талдау: Институт %d/30%%, Қызығушылық %d/40%%, Мансап %d/20%%, Пререквизит %d/10%%.",
                inst, inter, career, ready);
    }

    public CourseDto mapToDto(CourseEntity c, Set<String> completed, Set<String> enrolledCodes, Set<String> favoriteCodes) {
        CourseDto dto = new CourseDto();
        dto.setId(c.getId());
        dto.setCode(c.getCode());
        dto.setTitleKk(c.getTitleKk());
        dto.setTitleRu(c.getTitleRu());
        dto.setTitleEn(c.getTitleEn());
        dto.setInstitute(c.getInstitute());
        dto.setCredits(c.getCredits());
        dto.setSemester(c.getSemester());
        dto.setPrerequisiteCode(c.getPrerequisiteCode());
        boolean prereqMet = c.getPrerequisiteCode() == null
                || c.getPrerequisiteCode().isBlank()
                || completed.contains(c.getPrerequisiteCode())
                || enrolledCodes.contains(c.getPrerequisiteCode());
        dto.setPrerequisiteMet(prereqMet);
        dto.setDescriptionKk(c.getDescriptionKk());
        dto.setDescriptionRu(c.getDescriptionRu());
        dto.setDescriptionEn(c.getDescriptionEn());
        dto.setCareerOutcome(c.getCareerOutcome());
        dto.setTags(c.getTagList());
        dto.setEnrolled(enrolledCodes.contains(c.getCode()));
        dto.setFavorite(favoriteCodes.contains(c.getCode()));
        return dto;
    }

    public String askAiAdvisor(String question, String lang) {
        String q = question == null ? "" : question.toLowerCase();
        if (q.contains("25") || q.contains("кредит") || q.contains("credit")) {
            if ("ru".equals(lang)) return "В ЗКАТУ максимальный лимит элективных дисциплин в ИУП составляет строго 25 кредитов. Система автоматически контролирует этот порог.";
            if ("en".equals(lang)) return "At ZKATU, the strict maximum limit for elective courses in your Individual Study Plan is 25 credits.";
            return "БҚАТУ-да жеке оқу жоспарындағы (ЖОЖ) элективті пәндердің ең жоғарғы шегі қатаң түрде 25 кредитті құрайды.";
        }
        if (q.contains("пререквизит") || q.contains("prerequisite")) {
            if ("ru".equals(lang)) return "Если у дисциплины указан обязательный пререквизит (например, CS-101 или IT-3401), он должен быть уже пройден или включён в ваш ИУП.";
            if ("en".equals(lang)) return "If a course requires a mandatory prerequisite (e.g., CS-101 or IT-3401), you must have completed it or added it to your plan first.";
            return "Егер пәннің міндетті пререквизиті болса (мысалы, CS-101 немесе IT-3401), ол сізде бұрын өтілген немесе ЖОЖ-ға қосылған болуы шарт.";
        }
        if ("ru".equals(lang)) return "Я AI-консультант ЗКАТУ. Выберите институт и теги интересов слева — я рассчитаю точный взвешенный балл по 4 критериям.";
        if ("en".equals(lang)) return "I am the ZKATU AI Advisor. Select your institute and interests on the left to get a weighted 4-factor recommendation score.";
        return "Мен БҚАТУ AI-кеңесшісімін. Сол жақтағы сауалнаманы толтырыңыз — мен 4 критерий бойынша нақты сәйкестік пайызын есептеп беремін.";
    }
}
