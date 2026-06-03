package com.edustack.server1.service;

import com.edustack.server1.config.AppProperties;
import com.edustack.server1.model.Course;
import com.edustack.server1.model.Purchase;
import com.edustack.server1.model.User;
import com.edustack.server1.repository.CourseRepository;
import com.edustack.server1.repository.PurchaseRepository;
import com.edustack.server1.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionListParams;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class WebhookService {
    private final UserRepository users;
    private final CourseRepository courses;
    private final PurchaseRepository purchases;
    private final AppProperties properties;
    private final ObjectMapper objectMapper;

    public WebhookService(UserRepository users, CourseRepository courses, PurchaseRepository purchases,
                          AppProperties properties, ObjectMapper objectMapper) {
        this.users = users;
        this.courses = courses;
        this.purchases = purchases;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public void clerkWebhook(String payload) throws Exception {
        JsonNode root = objectMapper.readTree(payload);
        String type = root.path("type").asText();
        JsonNode data = root.path("data");
        String userId = data.path("id").asText();

        if ("user.deleted".equals(type)) {
            users.deleteById(userId);
            return;
        }

        if ("user.created".equals(type) || "user.updated".equals(type)) {
            User user = users.findById(userId).orElseGet(User::new);
            user.setId(userId);
            user.setEmail(data.path("email_addresses").path(0).path("email_address").asText(""));
            String name = (data.path("first_name").asText("") + " " + data.path("last_name").asText("")).trim();
            user.setName(name.isBlank() ? "User" : name);
            user.setImageUrl(data.path("image_url").asText(""));
            users.save(user);
        }
    }

    public void stripeWebhook(String payload, String signature) throws Exception {
        Event event = Webhook.constructEvent(payload, signature, properties.getStripeWebhookSecret());
        switch (event.getType()) {
            case "payment_intent.succeeded" -> completePurchase(event);
            case "payment_intent.payment_failed" -> failPurchase(event);
            default -> {
            }
        }
    }

    private void completePurchase(Event event) throws Exception {
        Purchase purchase = purchaseFromEvent(event);
        purchase.setStatus("completed");
        purchases.save(purchase);

        User user = users.findById(purchase.getUserId()).orElse(null);
        Course course = courses.findById(purchase.getCourseId()).orElse(null);
        if (user == null || course == null) return;

        if (!user.getEnrolledCourses().contains(course.getId())) {
            user.getEnrolledCourses().add(course.getId());
            users.save(user);
        }
        if (!course.getEnrolledStudents().contains(user.getId())) {
            course.getEnrolledStudents().add(user.getId());
            courses.save(course);
        }
    }

    private void failPurchase(Event event) throws Exception {
        Purchase purchase = purchaseFromEvent(event);
        purchase.setStatus("failed");
        purchases.save(purchase);
    }

    private Purchase purchaseFromEvent(Event event) throws Exception {
        PaymentIntent intent = (PaymentIntent) event.getDataObjectDeserializer()
                .getObject()
                .orElseThrow(() -> new IllegalStateException("Unable to deserialize Stripe event."));

        SessionListParams params = SessionListParams.builder()
                .setPaymentIntent(intent.getId())
                .build();
        Session session = Session.list(params).getData().stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Stripe checkout session not found."));

        String purchaseId = session.getMetadata().get("purchaseId");
        return purchases.findById(purchaseId)
                .orElseThrow(() -> new IllegalStateException("Purchase not found."));
    }
}
