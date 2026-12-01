package kz.zkatu.electives.controller;

import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.entity.RecommendationHistoryEntity;
import kz.zkatu.electives.entity.UserEntity;
import kz.zkatu.electives.exception.ApiException;
import kz.zkatu.electives.repository.UserRepository;
import kz.zkatu.electives.service.PdfExportService;
import kz.zkatu.electives.service.StudentPlanService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentPlanService planService;
    private final UserRepository userRepository;
    private final PdfExportService pdfExportService;

    public StudentController(StudentPlanService planService,
                             UserRepository userRepository,
                             PdfExportService pdfExportService) {
        this.planService = planService;
        this.userRepository = userRepository;
        this.pdfExportService = pdfExportService;
    }

    @GetMapping("/plan")
    public List<CourseDto> getPlan(Authentication auth) {
        return planService.getStudentEnrollments(requireStudent(auth));
    }

    @PostMapping("/plan/{code}")
    public List<CourseDto> addCourse(@PathVariable String code, Authentication auth) {
        return planService.enrollCourse(requireStudent(auth), code);
    }

    @DeleteMapping("/plan/{code}")
    public List<CourseDto> removeCourse(@PathVariable String code, Authentication auth) {
        return planService.removeCourse(requireStudent(auth), code);
    }

    @GetMapping("/favorites")
    public List<CourseDto> getFavorites(Authentication auth) {
        return planService.getStudentFavorites(requireStudent(auth));
    }

    @PostMapping("/favorites/{code}")
    public Map<String, Object> toggleFavorite(@PathVariable String code, Authentication auth) {
        boolean isFav = planService.toggleFavorite(requireStudent(auth), code);
        return Map.of("code", code.toUpperCase(), "favorite", isFav);
    }

    @GetMapping("/history")
    public List<Map<String, Object>> getHistory(Authentication auth) {
        List<RecommendationHistoryEntity> items = planService.getStudentHistory(requireStudent(auth));
        return items.stream().map(h -> Map.<String, Object>of(
                "id", h.getId(),
                "institute", h.getInstitute() != null ? h.getInstitute() : "",
                "interests", h.getInterests() != null ? h.getInterests() : "",
                "careerGoal", h.getCareerGoal() != null ? h.getCareerGoal() : "",
                "topCourseCode", h.getTopCourseCode() != null ? h.getTopCourseCode() : "",
                "topMatchScore", h.getTopMatchScore(),
                "createdAt", h.getCreatedAt().toString()
        )).toList();
    }

    @GetMapping("/plan/pdf")
    public ResponseEntity<byte[]> downloadPdf(@RequestParam(defaultValue = "kk") String lang, Authentication auth) {
        UserEntity student = requireStudent(auth);
        List<CourseDto> courses = planService.getStudentEnrollments(student);
        byte[] pdfBytes = pdfExportService.generateStudyPlanPdf(student, courses, lang);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ZKATU_IUP_" + student.getUsername() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    private UserEntity requireStudent(Authentication auth) {
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Student not found"));
    }
}
