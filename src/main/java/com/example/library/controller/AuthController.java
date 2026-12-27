package com.example.library.controller;

import com.example.library.dto.LoginRequest;
import com.example.library.dto.LoginResponse;
import com.example.library.dto.ResendConfirmationRequest;
import com.example.library.exception.EmailNotVerifiedException;
import com.example.library.security.TokenService;
import com.example.library.security.UserPrincipal;
import com.example.library.service.EmailVerificationService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password())
        );
        UserPrincipal user = (UserPrincipal) authentication.getPrincipal();
        if ( !user.isEmailVerified()) {
            throw new EmailNotVerifiedException("Confirm your email before logging in");
        }

        return new LoginResponse(tokenService.createToken(user.getId()));
    }

    @GetMapping("/confirm")
    public String confirm(@RequestParam String token) {
        emailVerificationService.confirm(token);
        return "Email confirmed.";
    }

    @PostMapping("/resend-confirmation")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void resendConfirmation(@Valid @RequestBody ResendConfirmationRequest request) {
        emailVerificationService.resend(request.email());
    }
}
