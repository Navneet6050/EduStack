package com.edustack.server1.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ApiResponse {
    private ApiResponse() {
    }

    public static Map<String, Object> ok() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", true);
        return body;
    }

    public static Map<String, Object> ok(String key, Object value) {
        Map<String, Object> body = ok();
        body.put(key, value);
        return body;
    }

    public static Map<String, Object> message(String message) {
        Map<String, Object> body = ok();
        body.put("message", message);
        return body;
    }

    public static Map<String, Object> error(String message) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("success", false);
        body.put("message", message);
        return body;
    }
}
