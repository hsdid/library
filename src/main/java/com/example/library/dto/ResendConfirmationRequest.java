package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;

public record ResendConfirmationRequest(@NotBlank String email) {
}
