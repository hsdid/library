package com.example.library.mail;

public record ConfirmationRequestedEvent(String email, String token) {
}
