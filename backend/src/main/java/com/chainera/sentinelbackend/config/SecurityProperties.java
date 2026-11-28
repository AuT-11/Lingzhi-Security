package com.chainera.sentinelbackend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.security")
public record SecurityProperties(String tokenSecret, long tokenExpireHours) {
}
