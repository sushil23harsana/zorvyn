package com.zorvyn.financedashboard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rate-limit")
public record RateLimitProperties(
        long capacity,
        long durationMinutes
) {
}
