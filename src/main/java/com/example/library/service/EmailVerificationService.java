package com.example.library.service;

import com.example.library.exception.InvalidConfirmationTokenException;
import com.example.library.mail.ConfirmationRequestedEvent;
import com.example.library.mail.EmailVerificationProperties;
import com.example.library.model.EmailVerificationToken;
import com.example.library.model.User;
import com.example.library.repository.EmailVerificationTokenRepository;
import com.example.library.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;

@Slf4j
@AllArgsConstructor
@Service
public class EmailVerificationService {
    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final EmailVerificationProperties properties;

    @Transactional
    public void sendConfirmation(User user) {
        String token = UUID.randomUUID().toString();

        tokenRepository.deleteByUserId(user.getId());
        tokenRepository.save(new EmailVerificationToken(
                UUID.randomUUID(),
                hash(token),
                user,
                Instant.now().plus(properties.tokenTtl())
        ));

        log.info("Confirmation link created for user {}", user.getId());
        eventPublisher.publishEvent(new ConfirmationRequestedEvent(user.getEmail(), token));
    }

    @Transactional
    public void confirm(String token) {
        User user = tokenRepository.findByTokenHashAndExpiresAtAfter(hash(token), Instant.now())
                .orElseThrow(() -> new InvalidConfirmationTokenException("Confirmation link is invalid or expired"))
                .getUser();

        user.verifyEmail();
        tokenRepository.deleteByUserId(user.getId());
        log.info("User {} confirmed email", user.getId());
    }

    @Transactional
    public void resend(String email) {
        userRepository.findByEmail(email.toLowerCase(Locale.ROOT))
                .filter(user -> !user.isEmailVerified())
                .ifPresent(this::sendConfirmation);
    }

    private static String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
