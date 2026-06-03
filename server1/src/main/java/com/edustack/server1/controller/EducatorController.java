package com.edustack.server1.controller;

import com.edustack.server1.dto.ApiResponse;
import com.edustack.server1.security.AuthService;
import com.edustack.server1.security.AuthUser;
import com.edustack.server1.service.EducatorService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/educator")
public class EducatorController {
    private final AuthService authService;
    private final EducatorService educatorService;

    public EducatorController(AuthService authService, EducatorService educatorService) {
        this.authService = authService;
        this.educatorService = educatorService;
    }

    @GetMapping("/update-role")
    Map<String, Object> updateRole(HttpServletRequest request) {
        return ApiResponse.message(educatorService.requestEducatorRole(authService.currentUser(request)));
    }

    @PostMapping("/verify-otp")
    Map<String, Object> verifyOtp() {
        return ApiResponse.error("OTP approval flow is replaced by admin approval in the Spring backend scaffold.");
    }

    @PostMapping("/add-course")
    Map<String, Object> addCourse(HttpServletRequest request, @RequestParam String courseData,
                                  @RequestParam("image") MultipartFile image) throws Exception {
        educatorService.addCourse(authService.requireEducator(request), courseData, image);
        return ApiResponse.message("Course Added");
    }

    @GetMapping("/courses")
    Map<String, Object> courses(HttpServletRequest request) {
        return ApiResponse.ok("courses", educatorService.educatorCourses(authService.requireEducator(request)));
    }

    @GetMapping("/course/{id}")
    Map<String, Object> course(HttpServletRequest request, @PathVariable String id) {
        return ApiResponse.ok("course", educatorService.educatorCourseById(authService.requireEducator(request), id));
    }

    @PutMapping("/update-course/{id}")
    Map<String, Object> updateCourse(HttpServletRequest request, @PathVariable String id,
                                     @RequestParam String courseData,
                                     @RequestParam(value = "image", required = false) MultipartFile image) throws Exception {
        educatorService.updateCourse(authService.requireEducator(request), id, courseData, image);
        return ApiResponse.message("Course Updated Successfully");
    }

    @GetMapping("/dashboard")
    Map<String, Object> dashboard(HttpServletRequest request) {
        return ApiResponse.ok("dashboardData", educatorService.dashboard(authService.requireEducator(request)));
    }

    @GetMapping("/enrolled-students")
    Map<String, Object> enrolledStudents(HttpServletRequest request) {
        return ApiResponse.ok("enrolledStudents", educatorService.enrolledStudents(authService.requireEducator(request)));
    }
}
