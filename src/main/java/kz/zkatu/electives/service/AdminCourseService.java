package kz.zkatu.electives.service;

import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.dto.CourseUpsertRequest;
import kz.zkatu.electives.entity.CourseEntity;
import kz.zkatu.electives.exception.ApiException;
import kz.zkatu.electives.repository.CourseRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class AdminCourseService {

    private final CourseRepository courseRepository;
    private final AiRecommendationService recommendationService;

    public AdminCourseService(CourseRepository courseRepository, AiRecommendationService recommendationService) {
        this.courseRepository = courseRepository;
        this.recommendationService = recommendationService;
    }

    @Transactional
    public CourseDto createCourse(CourseUpsertRequest req) {
        if (courseRepository.existsByCodeIgnoreCase(req.getCode())) {
            throw new ApiException(HttpStatus.CONFLICT, "Course with code already exists: " + req.getCode());
        }
        CourseEntity entity = new CourseEntity();
        applyFields(entity, req);
        CourseEntity saved = courseRepository.save(entity);
        return recommendationService.mapToDto(saved, Set.of(), Set.of(), Set.of());
    }

    @Transactional
    public CourseDto updateCourse(Long id, CourseUpsertRequest req) {
        CourseEntity entity = courseRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found with id: " + id));
        applyFields(entity, req);
        CourseEntity saved = courseRepository.save(entity);
        return recommendationService.mapToDto(saved, Set.of(), Set.of(), Set.of());
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
    }

    private void applyFields(CourseEntity entity, CourseUpsertRequest req) {
        entity.setCode(req.getCode().toUpperCase().trim());
        entity.setTitleKk(req.getTitleKk().trim());
        entity.setTitleRu(req.getTitleRu().trim());
        entity.setTitleEn(req.getTitleEn().trim());
        entity.setInstitute(req.getInstitute().trim());
        entity.setCredits(req.getCredits());
        entity.setSemester(req.getSemester().trim());
        entity.setPrerequisiteCode(req.getPrerequisiteCode() != null && !req.getPrerequisiteCode().isBlank()
                ? req.getPrerequisiteCode().toUpperCase().trim() : null);
        entity.setDescriptionKk(req.getDescriptionKk().trim());
        entity.setDescriptionRu(req.getDescriptionRu().trim());
        entity.setDescriptionEn(req.getDescriptionEn().trim());
        entity.setCareerOutcome(req.getCareerOutcome().trim());
        entity.setTags(req.getTags().toLowerCase().trim());
    }
}
