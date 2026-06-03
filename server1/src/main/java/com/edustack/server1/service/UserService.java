package com.edustack.server1.service;

import com.edustack.server1.config.AppProperties;
import com.edustack.server1.model.Course;
import com.edustack.server1.model.CourseProgress;
import com.edustack.server1.model.Purchase;
import com.edustack.server1.model.User;
import com.edustack.server1.repository.CourseProgressRepository;
import com.edustack.server1.repository.CourseRepository;
import com.edustack.server1.repository.PurchaseRepository;
import com.edustack.server1.repository.UserRepository;
import com.edustack.server1.security.AuthUser;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository users;
    private final CourseRepository courses;
    private final PurchaseRepository purchases;
    private final CourseProgressRepository progressRepository;
    private final AppProperties properties;

    public UserService(UserRepository users, CourseRepository courses, PurchaseRepository purchases,
                       CourseProgressRepository progressRepository, AppProperties properties) {
        this.users = users;
        this.courses = courses;
        this.purchases = purchases;
        this.progressRepository = progressRepository;
        this.properties = properties;
    }

    public User ensureLocalUser(AuthUser authUser) {
        return users.findById(authUser.userId()).orElseGet(() -> {
            User user = new User();
            user.setId(authUser.userId());
            user.setEmail(authUser.email() == null ? "" : authUser.email());
            user.setName(authUser.name() == null ? "User" : authUser.name());
            user.setImageUrl(authUser.imageUrl() == null ? "" : authUser.imageUrl());
            return users.save(user);
        });
    }

    public List<Course> enrolledCourses(AuthUser authUser) {
        User user = ensureLocalUser(authUser);
        if (user.getEnrolledCourses() == null || user.getEnrolledCourses().isEmpty()) return List.of();
        return courses.findAllById(user.getEnrolledCourses());
    }

    public String purchaseCourse(AuthUser authUser, String courseId, String origin) throws Exception {
        User user = ensureLocalUser(authUser);
        Course course = courses.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Data Not Found"));

        double amount = course.getCoursePrice() - (course.getDiscount() * course.getCoursePrice() / 100.0);
        Purchase purchase = new Purchase();
        purchase.setCourseId(course.getId());
        purchase.setUserId(user.getId());
        purchase.setAmount(amount);
        purchase = purchases.save(purchase);

        String currency = properties.getCurrency() == null ? "usd" : properties.getCurrency().toLowerCase();
        long unitAmount = Math.round(amount * 100);

        SessionCreateParams.LineItem lineItem = SessionCreateParams.LineItem.builder()
                .setQuantity(1L)
                .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                        .setCurrency(currency)
                        .setUnitAmount(unitAmount)
                        .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                .setName(course.getCourseTitle())
                                .build())
                        .build())
                .build();

        Session session = Session.create(SessionCreateParams.builder()
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(origin + "/loading/my-enrollments")
                .setCancelUrl(origin + "/")
                .addLineItem(lineItem)
                .putMetadata("purchaseId", purchase.getId())
                .build());

        return session.getUrl();
    }

    public String updateProgress(AuthUser authUser, String courseId, String lectureId) {
        CourseProgress progress = progressRepository.findByUserIdAndCourseId(authUser.userId(), courseId)
                .orElseGet(() -> {
                    CourseProgress created = new CourseProgress();
                    created.setUserId(authUser.userId());
                    created.setCourseId(courseId);
                    return created;
                });

        List<String> completed = progress.getLectureCompleted();
        if (completed == null) {
            completed = new ArrayList<>();
            progress.setLectureCompleted(completed);
        }

        String message;
        if (completed.contains(lectureId)) {
            completed.remove(lectureId);
            message = "Lecture Unmarked";
        } else {
            completed.add(lectureId);
            message = "Lecture Completed";
        }
        progressRepository.save(progress);
        return message;
    }

    public CourseProgress progress(AuthUser authUser, String courseId) {
        return progressRepository.findByUserIdAndCourseId(authUser.userId(), courseId).orElse(null);
    }

    public String rate(AuthUser authUser, String courseId, int rating) {
        if (courseId == null || rating < 1 || rating > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid details");
        }
        User user = ensureLocalUser(authUser);
        if (user.getEnrolledCourses() == null || !user.getEnrolledCourses().contains(courseId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User has not purchased this course.");
        }

        Course course = courses.findById(courseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found."));

        Course.CourseRating existing = course.getCourseRatings().stream()
                .filter(item -> authUser.userId().equals(item.getUserId()))
                .findFirst()
                .orElse(null);

        if (existing == null) {
            Course.CourseRating newRating = new Course.CourseRating();
            newRating.setUserId(authUser.userId());
            newRating.setRating(rating);
            course.getCourseRatings().add(newRating);
        } else {
            existing.setRating(rating);
        }
        courses.save(course);
        return "Rating Updated";
    }
}
