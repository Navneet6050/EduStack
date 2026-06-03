package com.edustack.server1.controller;

import com.edustack.server1.dto.ApiResponse;
import com.edustack.server1.service.CourseService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/course")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/all")
    Map<String, Object> all() {
        return ApiResponse.ok("courses", courseService.allPublishedCourses());
    }

    @GetMapping("/{id}")
    Map<String, Object> byId(@PathVariable String id) {
        return ApiResponse.ok("courseData", courseService.publicCourseById(id));
    }

    @PostMapping("/{id}/video-duration")
    Map<String, Object> videoDuration(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = ApiResponse.ok();
        response.put("duration", 0);
        response.put("message", "YouTube duration lookup is not implemented in the Spring backend yet.");
        return response;
    }
}
