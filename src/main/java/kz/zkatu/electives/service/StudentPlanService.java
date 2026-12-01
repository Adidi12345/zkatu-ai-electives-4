package kz.zkatu.electives.service;

import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.entity.*;
import kz.zkatu.electives.exception.ApiException;
import kz.zkatu.electives.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class StudentPlanService {

    public static final int MAX_CREDITS = 25;

    private final StudentEnrollmentRepository enrollmentRepository;
    private final StudentFavoriteRepository favoriteRepository;
    private final RecommendationHistoryRepository historyRepository;
    private final CourseRepository courseRepository;
    private final AiRecommendationService recommendationService;

    public StudentPlanService(StudentEnrollmentRepository enrollmentRepository,
                              StudentFavoriteRepository favoriteRepository,
                              RecommendationHistoryRepository historyRepository,
                              CourseRepository courseRepository,
                              AiRecommendationService recommendationService) {
        this.enrollmentRepository = enrollmentRepository;
        this.favoriteRepository = favoriteRepository;
        this.historyRepository = historyRepository;
        this.courseRepository = courseRepository;
        this.recommendationService = recommendationService;
    }

    public List<CourseDto> getStudentEnrollments(UserEntity student) {
        List<StudentEnrollmentEntity> list = enrollmentRepository.findByUserIdOrderBySelectedAtAsc(student.getId());
        Set<String> completed = student.getCompletedCourseSet();
        Set<String> enrolledCodes = list.stream().map(e -> e.getCourse().getCode()).collect(Collectors.toSet());
        Set<String> favCodes = favoriteRepository.findByUserIdOrderByCreatedAtDesc(student.getId()).stream()
                .map(f -> f.getCourse().getCode()).collect(Collectors.toSet());

        return list.stream()
                .map(e -> recommendationService.mapToDto(e.getCourse(), completed, enrolledCodes, favCodes))
                .toList();
    }

    @Transactional
    public List<CourseDto> enrollCourse(UserEntity student, String courseCode) {
        CourseEntity course = courseRepository.findByCodeIgnoreCase(courseCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found: " + courseCode));

        if (enrollmentRepository.findByUserIdAndCourseCodeIgnoreCase(student.getId(), course.getCode()).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Course already in your study plan: " + course.getCode());
        }

        List<StudentEnrollmentEntity> current = enrollmentRepository.findByUserIdOrderBySelectedAtAsc(student.getId());
        int currentCredits = current.stream().mapToInt(e -> e.getCourse().getCredits()).sum();

        if (currentCredits + course.getCredits() > MAX_CREDITS) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Credit limit exceeded: maximum allowed is " + MAX_CREDITS + " credits (current: " + currentCredits + ")");
        }

        // Mandatory prerequisite check
        String prereq = course.getPrerequisiteCode();
        if (prereq != null && !prereq.isBlank()) {
            boolean hasCompleted = student.getCompletedCourseSet().contains(prereq);
            boolean hasEnrolled = current.stream().anyMatch(e -> e.getCourse().getCode().equalsIgnoreCase(prereq));
            if (!hasCompleted && !hasEnrolled) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Mandatory prerequisite not met: " + prereq + " is required before selecting " + course.getCode());
            }
        }

        StudentEnrollmentEntity enrollment = new StudentEnrollmentEntity();
        enrollment.setUser(student);
        enrollment.setCourse(course);
        enrollmentRepository.save(enrollment);

        return getStudentEnrollments(student);
    }

    @Transactional
    public List<CourseDto> removeCourse(UserEntity student, String courseCode) {
        StudentEnrollmentEntity enrollment = enrollmentRepository
                .findByUserIdAndCourseCodeIgnoreCase(student.getId(), courseCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Enrollment not found for course: " + courseCode));

        // Prevent removing a course if another enrolled course depends on it as prerequisite
        List<StudentEnrollmentEntity> current = enrollmentRepository.findByUserIdOrderBySelectedAtAsc(student.getId());
        for (StudentEnrollmentEntity other : current) {
            if (!other.getCourse().getCode().equalsIgnoreCase(courseCode)
                    && courseCode.equalsIgnoreCase(other.getCourse().getPrerequisiteCode())
                    && !student.getCompletedCourseSet().contains(courseCode)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Cannot remove " + courseCode + " because " + other.getCourse().getCode() + " requires it as a prerequisite");
            }
        }

        enrollmentRepository.delete(enrollment);
        return getStudentEnrollments(student);
    }

    @Transactional
    public boolean toggleFavorite(UserEntity student, String courseCode) {
        CourseEntity course = courseRepository.findByCodeIgnoreCase(courseCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found: " + courseCode));

        var existing = favoriteRepository.findByUserIdAndCourseCodeIgnoreCase(student.getId(), course.getCode());
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return false;
        } else {
            StudentFavoriteEntity fav = new StudentFavoriteEntity();
            fav.setUser(student);
            fav.setCourse(course);
            favoriteRepository.save(fav);
            return true;
        }
    }

    public List<CourseDto> getStudentFavorites(UserEntity student) {
        Set<String> completed = student.getCompletedCourseSet();
        Set<String> enrolledCodes = enrollmentRepository.findByUserIdOrderBySelectedAtAsc(student.getId()).stream()
                .map(e -> e.getCourse().getCode()).collect(Collectors.toSet());
        List<StudentFavoriteEntity> favs = favoriteRepository.findByUserIdOrderByCreatedAtDesc(student.getId());
        Set<String> favCodes = favs.stream().map(f -> f.getCourse().getCode()).collect(Collectors.toSet());

        return favs.stream()
                .map(f -> recommendationService.mapToDto(f.getCourse(), completed, enrolledCodes, favCodes))
                .toList();
    }

    public List<RecommendationHistoryEntity> getStudentHistory(UserEntity student) {
        return historyRepository.findTop20ByUserIdOrderByCreatedAtDesc(student.getId());
    }
}
