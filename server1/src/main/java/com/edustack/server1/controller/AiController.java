package com.edustack.server1.controller;

import com.edustack.server1.dto.ApiResponse;
import com.edustack.server1.security.AuthService;
import com.edustack.server1.service.AiService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    private final AuthService authService;
    private final AiService aiService;

    public AiController(AuthService authService, AiService aiService) {
        this.authService = authService;
        this.aiService = aiService;
    }

    @PostMapping("/generate-outline")
    Map<String, Object> outline(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        authService.currentUser(request);
        Map<String, Object> response = new LinkedHashMap<>(ApiResponse.ok());
        response.putAll(aiService.outline(String.valueOf(body.get("topic"))));
        return response;
    }

    @PostMapping("/generate-description")
    Map<String, Object> description(HttpServletRequest request, @RequestBody Map<String, Object> body) {
        authService.currentUser(request);
        return ApiResponse.ok("description", aiService.description(String.valueOf(body.get("topic"))));
    }
}
