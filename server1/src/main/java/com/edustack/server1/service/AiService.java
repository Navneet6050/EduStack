package com.edustack.server1.service;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AiService {
    public Map<String, Object> outline(String topic) {
        return Map.of(
                "courseTitle", topic + " Masterclass",
                "chapters", List.of(
                        Map.of(
                                "chapterTitle", "Introduction",
                                "chapterContent", List.of(
                                        Map.of("lectureTitle", "Course Overview", "lectureDuration", 5, "lectureUrl", "https://youtu.be/example", "isPreviewFree", true),
                                        Map.of("lectureTitle", "Prerequisites", "lectureDuration", 10, "lectureUrl", "https://youtu.be/example", "isPreviewFree", true)
                                )
                        ),
                        Map.of(
                                "chapterTitle", "Core Concepts",
                                "chapterContent", List.of(
                                        Map.of("lectureTitle", "Getting Started", "lectureDuration", 15, "lectureUrl", "https://youtu.be/example", "isPreviewFree", false)
                                )
                        )
                )
        );
    }

    public String description(String topic) {
        return "<p><strong>" + topic + "</strong> is a comprehensive course designed to master the fundamentals and advanced concepts.</p>"
                + "<p>By the end of this course, you will be able to build professional applications and understand the core principles.</p>";
    }
}
