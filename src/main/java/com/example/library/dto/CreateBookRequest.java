package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record CreateBookRequest(
        @NotBlank String title,
        @NotNull UUID authorId,
        @NotNull UUID categoryId,
        @NotNull @Positive Integer numberOfPages
) {
}
