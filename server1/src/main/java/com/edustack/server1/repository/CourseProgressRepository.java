package com.edustack.server1.repository;

import com.edustack.server1.model.CourseProgress;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CourseProgressRepository extends MongoRepository<CourseProgress, String> {
    Optional<CourseProgress> findByUserIdAndCourseId(String userId, String courseId);
}
