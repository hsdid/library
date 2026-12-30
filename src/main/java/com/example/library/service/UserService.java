package com.example.library.service;

import com.example.library.dto.RegisterUserRequest;
import com.example.library.dto.UserResponse;
import com.example.library.exception.UserAlreadyExistsException;
import com.example.library.model.Role;
import com.example.library.model.User;
import com.example.library.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Slf4j
@AllArgsConstructor
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;

    @Transactional
    public UserResponse register(RegisterUserRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User with this email already exists");
        }

        User user = userRepository.save(new User(
                UUID.randomUUID(),
                request.firstName(),
                request.lastName(),
                email,
                request.city(),
                passwordEncoder.encode(request.password()),
                Role.USER,
                false
        ));
        log.info("User {} registered", user.getId());
        emailVerificationService.sendConfirmation(user);

        return UserResponse.from(user);
    }
}
