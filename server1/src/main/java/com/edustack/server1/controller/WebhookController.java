package com.edustack.server1.controller;

import com.edustack.server1.dto.ApiResponse;
import com.edustack.server1.service.WebhookService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WebhookController {
    private final WebhookService webhookService;

    public WebhookController(WebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @GetMapping("/")
    String home() {
        return "Hello India!";
    }

    @PostMapping("/clerk")
    Map<String, Object> clerk(@RequestBody String payload) throws Exception {
        webhookService.clerkWebhook(payload);
        return Map.of();
    }

    @PostMapping("/stripe")
    Map<String, Object> stripe(@RequestBody String payload,
                               @RequestHeader("Stripe-Signature") String signature) throws Exception {
        webhookService.stripeWebhook(payload, signature);
        return Map.of("received", true);
    }
}
