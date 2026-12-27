package com.example.library.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("app.email-verification")
public record EmailVerificationProperties(
        String from,
        String baseUrl,
        Duration tokenTtl,
        Duration resendCooldown
) {
}
