package com.edustack.server1.repository;

import com.edustack.server1.model.Purchase;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PurchaseRepository extends MongoRepository<Purchase, String> {
    List<Purchase> findByCourseIdInAndStatus(List<String> courseIds, String status);
}
