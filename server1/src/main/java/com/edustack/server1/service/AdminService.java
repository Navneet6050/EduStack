package com.edustack.server1.service;

import com.edustack.server1.model.EducatorRequest;
import com.edustack.server1.repository.CourseRepository;
import com.edustack.server1.repository.EducatorRequestRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {
    private final EducatorRequestRepository educatorRequests;
    private final CourseRepository courses;

    public AdminService(EducatorRequestRepository educatorRequests, CourseRepository courses) {
        this.educatorRequests = educatorRequests;
        this.courses = courses;
    }

    public List<EducatorRequest> pendingRequests() {
        return educatorRequests.findByStatus("pending");
    }

    public void approveEducator(String requestId) {
        EducatorRequest request = educatorRequests.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));
        request.setStatus("approved");
        educatorRequests.save(request);
    }

    public void rejectEducator(String requestId) {
        EducatorRequest request = educatorRequests.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));
        request.setStatus("rejected");
        educatorRequests.save(request);
    }

    public void deleteCourse(String courseId) {
        courses.deleteById(courseId);
    }
}
