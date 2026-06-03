package com.edustack.server1.service;

import com.cloudinary.Cloudinary;
import com.edustack.server1.model.Course;
import com.edustack.server1.model.EducatorRequest;
import com.edustack.server1.model.Purchase;
import com.edustack.server1.model.User;
import com.edustack.server1.repository.CourseRepository;
import com.edustack.server1.repository.EducatorRequestRepository;
import com.edustack.server1.repository.PurchaseRepository;
import com.edustack.server1.repository.UserRepository;
import com.edustack.server1.security.AuthUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EducatorService {
    private final CourseRepository courses;
    private final UserRepository users;
    private final PurchaseRepository purchases;
    private final EducatorRequestRepository educatorRequests;
    private final Cloudinary cloudinary;
    private final ObjectMapper objectMapper;
    private final NotificationService notificationService;

    public EducatorService(CourseRepository courses, UserRepository users, PurchaseRepository purchases,
                           EducatorRequestRepository educatorRequests, Cloudinary cloudinary, ObjectMapper objectMapper,
                           NotificationService notificationService) {
        this.courses = courses;
        this.users = users;
        this.purchases = purchases;
        this.educatorRequests = educatorRequests;
        this.cloudinary = cloudinary;
        this.objectMapper = objectMapper;
        this.notificationService = notificationService;
    }

    public String requestEducatorRole(AuthUser user) {
        EducatorRequest existing = educatorRequests.findByUserId(user.userId()).orElse(null);
        if (existing != null && "pending".equals(existing.getStatus())) {
            return "Request already pending.";
        }
        if (existing != null && "approved".equals(existing.getStatus())) {
            return "You are already an educator.";
        }

        EducatorRequest request = existing == null ? new EducatorRequest() : existing;
        request.setUserId(user.userId());
        request.setUserName(user.name());
        request.setUserEmail(user.email() == null ? "" : user.email());
        request.setStatus("pending");
        educatorRequests.save(request);
        return notificationService.notifyAdminOfEducatorRequest(request);
    }

    public void addCourse(AuthUser educator, String courseData, MultipartFile image) throws Exception {
        if (image == null || image.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thumbnail Not Attached");
        }
        Course course = objectMapper.readValue(courseData, Course.class);
        course.setEducator(educator.userId());
        course = courses.save(course);

        @SuppressWarnings("unchecked")
        Map<String, Object> upload = cloudinary.uploader().upload(image.getBytes(), Map.of(
                "resource_type", "image",
                "transformation", List.of(Map.of("width", 1280, "height", 720, "crop", "fill"))
        ));
        course.setCourseThumbnail(String.valueOf(upload.get("secure_url")));
        courses.save(course);
    }

    public List<Course> educatorCourses(AuthUser educator) {
        return courses.findByEducator(educator.userId());
    }

    public Course educatorCourseById(AuthUser educator, String id) {
        return courses.findByEducatorAndId(educator.userId(), id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found or unauthorized"));
    }

    public void updateCourse(AuthUser educator, String id, String courseData, MultipartFile image) throws Exception {
        Course course = educatorCourseById(educator, id);
        Course incoming = objectMapper.readValue(courseData, Course.class);
        course.setCourseTitle(incoming.getCourseTitle());
        course.setCourseDescription(incoming.getCourseDescription());
        course.setCoursePrice(incoming.getCoursePrice());
        course.setDiscount(incoming.getDiscount());
        course.setCourseContent(incoming.getCourseContent());
        course.setPublished(incoming.isPublished());

        if (image != null && !image.isEmpty()) {
            @SuppressWarnings("unchecked")
            Map<String, Object> upload = cloudinary.uploader().upload(image.getBytes(), Map.of(
                    "resource_type", "image",
                    "transformation", List.of(Map.of("width", 1280, "height", 720, "crop", "fill"))
            ));
            course.setCourseThumbnail(String.valueOf(upload.get("secure_url")));
        }
        courses.save(course);
    }

    public Map<String, Object> dashboard(AuthUser educator) {
        List<Course> educatorCourses = courses.findByEducator(educator.userId());
        List<String> courseIds = educatorCourses.stream().map(Course::getId).toList();
        List<Purchase> completedPurchases = purchases.findByCourseIdInAndStatus(courseIds, "completed");

        double totalEarnings = completedPurchases.stream().mapToDouble(Purchase::getAmount).sum();
        List<Map<String, Object>> enrolledStudentsData = new ArrayList<>();

        for (Course course : educatorCourses) {
            if (course.getEnrolledStudents() == null) continue;
            for (String studentId : course.getEnrolledStudents()) {
                users.findById(studentId).ifPresent(student -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("courseTitle", course.getCourseTitle());
                    row.put("student", student);
                    enrolledStudentsData.add(row);
                });
            }
        }

        Map<String, Object> dashboardData = new LinkedHashMap<>();
        dashboardData.put("totalEarnings", totalEarnings);
        dashboardData.put("enrolledStudentsData", enrolledStudentsData);
        dashboardData.put("totalCourses", educatorCourses.size());
        return dashboardData;
    }

    public List<Map<String, Object>> enrolledStudents(AuthUser educator) {
        List<Course> educatorCourses = courses.findByEducator(educator.userId());
        List<String> courseIds = educatorCourses.stream().map(Course::getId).toList();
        List<Purchase> completedPurchases = purchases.findByCourseIdInAndStatus(courseIds, "completed");

        return completedPurchases.stream().map(purchase -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("student", users.findById(purchase.getUserId()).orElse(null));
            row.put("courseTitle", courses.findById(purchase.getCourseId()).map(Course::getCourseTitle).orElse(""));
            row.put("purchaseData", purchase.getCreatedAt());
            return row;
        }).toList();
    }
}
