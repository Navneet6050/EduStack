package com.edustack.server1.model;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("courseprogresses")
public class CourseProgress {
    @Id
    private String id;
    private String userId;
    private String courseId;
    private boolean completed;
    private List<String> lectureCompleted = new ArrayList<>();

    @JsonProperty("_id")
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public List<String> getLectureCompleted() { return lectureCompleted; }
    public void setLectureCompleted(List<String> lectureCompleted) { this.lectureCompleted = lectureCompleted; }
}
