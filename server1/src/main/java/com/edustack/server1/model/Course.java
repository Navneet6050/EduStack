package com.edustack.server1.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("courses")
public class Course {
    @Id
    private String id;
    private String courseTitle;
    private String courseDescription;
    private String courseThumbnail;
    private double coursePrice;
    @Field("isPublished")
    private boolean isPublished;
    private int discount;
    private List<Chapter> courseContent = new ArrayList<>();
    private List<CourseRating> courseRatings = new ArrayList<>();
    private String educator;
    private List<String> enrolledStudents = new ArrayList<>();
    @CreatedDate
    private Instant createdAt;
    @LastModifiedDate
    private Instant updatedAt;

    public static class Lecture {
        private String lectureId;
        private String lectureTitle;
        private double lectureDuration;
        private String lectureUrl;
        private boolean isPreviewFree;
        private int lectureOrder;

        public String getLectureId() { return lectureId; }
        public void setLectureId(String lectureId) { this.lectureId = lectureId; }
        public String getLectureTitle() { return lectureTitle; }
        public void setLectureTitle(String lectureTitle) { this.lectureTitle = lectureTitle; }
        public double getLectureDuration() { return lectureDuration; }
        public void setLectureDuration(double lectureDuration) { this.lectureDuration = lectureDuration; }
        public String getLectureUrl() { return lectureUrl; }
        public void setLectureUrl(String lectureUrl) { this.lectureUrl = lectureUrl; }
        @JsonProperty("isPreviewFree")
        public boolean isPreviewFree() { return isPreviewFree; }
        public void setPreviewFree(boolean previewFree) { isPreviewFree = previewFree; }
        public int getLectureOrder() { return lectureOrder; }
        public void setLectureOrder(int lectureOrder) { this.lectureOrder = lectureOrder; }
    }

    public static class Chapter {
        private String chapterId;
        private int chapterOrder;
        private String chapterTitle;
        private List<Lecture> chapterContent = new ArrayList<>();

        public String getChapterId() { return chapterId; }
        public void setChapterId(String chapterId) { this.chapterId = chapterId; }
        public int getChapterOrder() { return chapterOrder; }
        public void setChapterOrder(int chapterOrder) { this.chapterOrder = chapterOrder; }
        public String getChapterTitle() { return chapterTitle; }
        public void setChapterTitle(String chapterTitle) { this.chapterTitle = chapterTitle; }
        public List<Lecture> getChapterContent() { return chapterContent; }
        public void setChapterContent(List<Lecture> chapterContent) { this.chapterContent = chapterContent; }
    }

    public static class CourseRating {
        private String userId;
        private int rating;

        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        public int getRating() { return rating; }
        public void setRating(int rating) { this.rating = rating; }
    }

    @JsonProperty("_id")
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public String getCourseDescription() { return courseDescription; }
    public void setCourseDescription(String courseDescription) { this.courseDescription = courseDescription; }
    public String getCourseThumbnail() { return courseThumbnail; }
    public void setCourseThumbnail(String courseThumbnail) { this.courseThumbnail = courseThumbnail; }
    public double getCoursePrice() { return coursePrice; }
    public void setCoursePrice(double coursePrice) { this.coursePrice = coursePrice; }
    @JsonProperty("isPublished")
    public boolean isPublished() { return isPublished; }
    public void setPublished(boolean published) { isPublished = published; }
    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }
    public List<Chapter> getCourseContent() { return courseContent; }
    public void setCourseContent(List<Chapter> courseContent) { this.courseContent = courseContent; }
    public List<CourseRating> getCourseRatings() { return courseRatings; }
    public void setCourseRatings(List<CourseRating> courseRatings) { this.courseRatings = courseRatings; }
    public String getEducator() { return educator; }
    public void setEducator(String educator) { this.educator = educator; }
    public List<String> getEnrolledStudents() { return enrolledStudents; }
    public void setEnrolledStudents(List<String> enrolledStudents) { this.enrolledStudents = enrolledStudents; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
