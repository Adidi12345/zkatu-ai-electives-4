package kz.zkatu.electives.controller;

import jakarta.validation.Valid;
import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.dto.RecommendationRequest;
import kz.zkatu.electives.entity.UserEntity;
import kz.zkatu.electives.exception.ApiException;
import kz.zkatu.electives.repository.CourseRepository;
import kz.zkatu.electives.repository.UserRepository;
import kz.zkatu.electives.service.AiRecommendationService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/electives")
public class ElectiveController {

    private final AiRecommendationService aiService;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public ElectiveController(AiRecommendationService aiService,
                              UserRepository userRepository,
                              CourseRepository courseRepository) {
        this.aiService = aiService;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public List<CourseDto> getAllCourses(Authentication auth) {
        UserEntity user = resolveUser(auth);
        return aiService.getAllCoursesForUser(user);
    }

    @GetMapping("/compare")
    public List<CourseDto> compareCourses(@RequestParam String codes, Authentication auth) {
        Set<String> requested = Arrays.stream(codes.split(","))
                .map(s -> s.trim().toUpperCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        if (requested.size() < 2 || requested.size() > 3) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Provide between 2 and 3 course codes to compare");
        }
        UserEntity user = resolveUser(auth);
        Set<String> completed = user != null ? user.getCompletedCourseSet() : Set.of();
        return courseRepository.findAll().stream()
                .filter(c -> requested.contains(c.getCode().toUpperCase()))
                .map(c -> aiService.mapToDto(c, completed, Set.of(), Set.of()))
                .toList();
    }

    @PostMapping("/recommend")
    public List<CourseDto> recommend(@Valid @RequestBody RecommendationRequest request, Authentication auth) {
        UserEntity user = resolveUser(auth);
        return aiService.recommendAndSaveHistory(user, request);
    }

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> payload) {
        String message = payload.getOrDefault("message", "");
        String lang = payload.getOrDefault("lang", "kk");
        return Map.of("reply", aiService.askAiAdvisor(message, lang));
    }

    private UserEntity resolveUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return null;
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }
}
