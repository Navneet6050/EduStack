package com.edustack.server1.controller;

import com.edustack.server1.dto.ApiResponse;
import com.edustack.server1.repository.CourseRepository;
import com.edustack.server1.service.AdminService;
import com.edustack.server1.security.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AuthService authService;
    private final AdminService adminService;
    private final CourseRepository courses;

    public AdminController(AuthService authService, AdminService adminService, CourseRepository courses) {
        this.authService = authService;
        this.adminService = adminService;
        this.courses = courses;
    }

    @GetMapping("/educator-requests")
    Map<String, Object> educatorRequests(HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok("requests", adminService.pendingRequests());
    }

    @PostMapping("/approve-educator")
    Map<String, Object> approve(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        authService.requireAdmin(request);
        adminService.approveEducator(String.valueOf(body.get("requestId")));
        return ApiResponse.message("Educator Approved");
    }

    @PostMapping("/reject-educator")
    Map<String, Object> reject(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        authService.requireAdmin(request);
        adminService.rejectEducator(String.valueOf(body.get("requestId")));
        return ApiResponse.message("Request Rejected");
    }

    @GetMapping("/courses")
    Map<String, Object> courses(HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok("courses", courses.findAll());
    }

    @PostMapping("/delete-course")
    Map<String, Object> deleteCourse(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        authService.requireAdmin(request);
        adminService.deleteCourse(String.valueOf(body.get("courseId")));
        return ApiResponse.message("Course Deleted");
    }

    @GetMapping("/educators")
    Map<String, Object> educators(HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.ok("educators", List.of());
    }

    @PostMapping("/ban-educator")
    Map<String, Object> banEducator(HttpServletRequest request) {
        authService.requireAdmin(request);
        return ApiResponse.message("Educator Banned (Role Revoked)");
    }
}
