package com.edustack.server1.repository;

import com.edustack.server1.model.EducatorRequest;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EducatorRequestRepository extends MongoRepository<EducatorRequest, String> {
    Optional<EducatorRequest> findByUserId(String userId);
    List<EducatorRequest> findByStatus(String status);
}
