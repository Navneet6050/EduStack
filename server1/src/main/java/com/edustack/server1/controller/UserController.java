package com.edustack.server1.controller;

import com.edustack.server1.dto.ApiResponse;
import com.edustack.server1.security.AuthService;
import com.edustack.server1.security.AuthUser;
import com.edustack.server1.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {
    private final AuthService authService;
    private final UserService userService;

    public UserController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @GetMapping("/data")
    Map<String, Object> data(HttpServletRequest request) {
        AuthUser user = authService.currentUser(request);
        return ApiResponse.ok("user", userService.ensureLocalUser(user));
    }

    @GetMapping("/enrolled-courses")
    Map<String, Object> enrolled(HttpServletRequest request) {
        return ApiResponse.ok("enrolledCourses", userService.enrolledCourses(authService.currentUser(request)));
    }

    @PostMapping("/purchase")
    Map<String, Object> purchase(HttpServletRequest request, @RequestBody Map<String, Object> body,
                                 @RequestHeader(value = "Origin", defaultValue = "http://localhost:5173") String origin) throws Exception {
        String courseId = String.valueOf(body.get("courseId"));
        return ApiResponse.ok("session_url", userService.purchaseCourse(authService.currentUser(request), courseId, origin));
    }

    @PostMapping("/update-course-progress")
    Map<String, Object> updateProgress(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        String message = userService.updateProgress(authService.currentUser(request),
                String.valueOf(body.get("courseId")),
                String.valueOf(body.get("lectureId")));
        return ApiResponse.message(message);
    }

    @PostMapping("/get-course-progress")
    Map<String, Object> getProgress(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok("progressData", userService.progress(authService.currentUser(request), String.valueOf(body.get("courseId"))));
    }

    @PostMapping("/add-rating")
    Map<String, Object> addRating(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        int rating = ((Number) body.get("rating")).intValue();
        return ApiResponse.message(userService.rate(authService.currentUser(request), String.valueOf(body.get("courseId")), rating));
    }
}
