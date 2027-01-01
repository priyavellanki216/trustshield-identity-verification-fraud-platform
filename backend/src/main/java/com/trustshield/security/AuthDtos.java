package com.trustshield.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(@NotBlank @Email @Size(max = 200) String email,
                                  @NotBlank @Size(min = 12, max = 128) String password) {}
    public record LoginRequest(@NotBlank @Email @Size(max = 200) String email,
                               @NotBlank @Size(min = 12, max = 128) String password) {}
    public record AuthResponse(String accessToken, String tokenType, Instant expiresAt, String email, String role) {}
}
