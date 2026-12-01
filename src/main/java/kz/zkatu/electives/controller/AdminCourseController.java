package kz.zkatu.electives.controller;

import jakarta.validation.Valid;
import kz.zkatu.electives.dto.CourseDto;
import kz.zkatu.electives.dto.CourseUpsertRequest;
import kz.zkatu.electives.service.AdminCourseService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/courses")
public class AdminCourseController {

    private final AdminCourseService adminService;

    public AdminCourseController(AdminCourseService adminService) {
        this.adminService = adminService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CourseDto createCourse(@Valid @RequestBody CourseUpsertRequest request) {
        return adminService.createCourse(request);
    }

    @PutMapping("/{id}")
    public CourseDto updateCourse(@PathVariable Long id, @Valid @RequestBody CourseUpsertRequest request) {
        return adminService.updateCourse(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCourse(@PathVariable Long id) {
        adminService.deleteCourse(id);
    }
}
