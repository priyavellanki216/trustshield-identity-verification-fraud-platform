package com.trustshield.application;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Explicitly simulated check outcomes supplied by the portfolio demo client. */
public record SyntheticVerificationRequest(
        @NotNull Boolean nameMatches,
        @NotNull Boolean dateOfBirthMatches,
        @NotNull Boolean addressMatches,
        @NotNull Boolean emailVerified,
        @NotNull Boolean phoneVerified,
        @Min(0) @Max(20) int failedAttempts) {

    public boolean identityMatches() {
        return Boolean.TRUE.equals(nameMatches)
                && Boolean.TRUE.equals(dateOfBirthMatches)
                && Boolean.TRUE.equals(addressMatches);
    }
}
