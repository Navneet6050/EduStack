package com.edustack.server1.service;

import com.edustack.server1.model.Course;
import com.edustack.server1.repository.CourseRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {
    private final CourseRepository courses;

    public CourseService(CourseRepository courses) {
        this.courses = courses;
    }

    public List<Course> allPublishedCourses() {
        return courses.findByIsPublishedTrue();
    }

    public Course publicCourseById(String id) {
        Course course = courses.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        hidePaidLectureUrls(course);
        return course;
    }

    private void hidePaidLectureUrls(Course course) {
        if (course.getCourseContent() == null) return;
        for (Course.Chapter chapter : course.getCourseContent()) {
            if (chapter.getChapterContent() == null) continue;
            for (Course.Lecture lecture : chapter.getChapterContent()) {
                if (!lecture.isPreviewFree()) {
                    lecture.setLectureUrl("");
                }
            }
        }
    }
}
