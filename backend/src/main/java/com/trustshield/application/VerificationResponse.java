package com.trustshield.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record VerificationResponse(
        UUID verificationId,
        UUID applicationId,
        String providerCode,
        boolean nameMatch,
        boolean dateOfBirthMatch,
        boolean addressMatch,
        boolean emailVerified,
        boolean phoneVerified,
        int failedAttempts,
        int riskScore,
        String riskCategory,
        String decision,
        List<String> triggeredRules,
        String policyVersion,
        Instant evaluatedAt) {
}
