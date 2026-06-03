package com.edustack.server1.repository;

import com.edustack.server1.model.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CourseRepository extends MongoRepository<Course, String> {
    List<Course> findByIsPublishedTrue();
    List<Course> findByEducator(String educator);
    Optional<Course> findByEducatorAndId(String educator, String id);
}
