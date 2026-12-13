package com.gakkaweo.backend.ratelimit.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rate-limit")
public record RateLimitProperties(
    int guessPerMinute,
    int guessIpPerMinute,
    int readPerMinute,
    int ssePerMinute,
    int authPerMinute,
    int adminPerMinute,
    int bucketExpiryMinutes) {}
