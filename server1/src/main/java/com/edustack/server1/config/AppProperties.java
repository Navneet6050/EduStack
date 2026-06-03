package com.edustack.server1.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "edustack")
public class AppProperties {
    private String currency;
    private String adminEmail;
    private String frontendUrl;
    private String clerkSecretKey;
    private String stripeSecretKey;
    private String stripeWebhookSecret;
    private String cloudinaryName;
    private String cloudinaryApiKey;
    private String cloudinarySecretKey;
    private String geminiApiKey;

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getAdminEmail() { return adminEmail; }
    public void setAdminEmail(String adminEmail) { this.adminEmail = adminEmail; }
    public String getFrontendUrl() { return frontendUrl; }
    public void setFrontendUrl(String frontendUrl) { this.frontendUrl = frontendUrl; }
    public String getClerkSecretKey() { return clerkSecretKey; }
    public void setClerkSecretKey(String clerkSecretKey) { this.clerkSecretKey = clerkSecretKey; }
    public String getStripeSecretKey() { return stripeSecretKey; }
    public void setStripeSecretKey(String stripeSecretKey) { this.stripeSecretKey = stripeSecretKey; }
    public String getStripeWebhookSecret() { return stripeWebhookSecret; }
    public void setStripeWebhookSecret(String stripeWebhookSecret) { this.stripeWebhookSecret = stripeWebhookSecret; }
    public String getCloudinaryName() { return cloudinaryName; }
    public void setCloudinaryName(String cloudinaryName) { this.cloudinaryName = cloudinaryName; }
    public String getCloudinaryApiKey() { return cloudinaryApiKey; }
    public void setCloudinaryApiKey(String cloudinaryApiKey) { this.cloudinaryApiKey = cloudinaryApiKey; }
    public String getCloudinarySecretKey() { return cloudinarySecretKey; }
    public void setCloudinarySecretKey(String cloudinarySecretKey) { this.cloudinarySecretKey = cloudinarySecretKey; }
    public String getGeminiApiKey() { return geminiApiKey; }
    public void setGeminiApiKey(String geminiApiKey) { this.geminiApiKey = geminiApiKey; }
}
