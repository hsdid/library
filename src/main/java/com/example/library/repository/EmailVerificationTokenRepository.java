package com.example.library.repository;

import com.example.library.model.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {
    Optional<EmailVerificationToken> findByTokenHashAndExpiresAtAfter(String tokenHash, Instant now);

    boolean existsByUserIdAndCreatedAtAfter(UUID userId, Instant since);

    void deleteByUserId(UUID userId);
}
