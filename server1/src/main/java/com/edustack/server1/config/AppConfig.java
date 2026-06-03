package com.edustack.server1.config;

import com.cloudinary.Cloudinary;
import com.stripe.Stripe;
import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(AppProperties.class)
public class AppConfig {
    @Bean
    Cloudinary cloudinary(AppProperties properties) {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", properties.getCloudinaryName());
        config.put("api_key", properties.getCloudinaryApiKey());
        config.put("api_secret", properties.getCloudinarySecretKey());
        return new Cloudinary(config);
    }

    @Bean
    RestClient restClient() {
        return RestClient.create();
    }

    @Bean
    String stripeBootstrap(AppProperties properties) {
        if (properties.getStripeSecretKey() != null && !properties.getStripeSecretKey().isBlank()) {
            Stripe.apiKey = properties.getStripeSecretKey();
        }
        return "stripe-configured";
    }
}
