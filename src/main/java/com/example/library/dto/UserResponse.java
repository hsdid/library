package com.example.library.dto;

import com.example.library.model.User;

import java.util.UUID;

public record UserResponse(UUID id, String firstName, String lastName, String email, String city) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getCity()
        );
    }
}
