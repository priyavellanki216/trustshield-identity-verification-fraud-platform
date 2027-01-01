package com.trustshield.application;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RiskEngine {
    public RiskResult evaluate(OnboardingRequest request, long priorDeviceApplications) {
        return evaluate(request.identityMatch(), request.emailVerified(), request.phoneVerified(),
                request.verificationFailures(), priorDeviceApplications);
    }

    public RiskResult evaluate(boolean identityMatches, boolean emailVerified, boolean phoneVerified,
                               int verificationFailures, long priorDeviceApplications) {
        if (verificationFailures < 0) throw new IllegalArgumentException("verificationFailures must be non-negative");
        int score = 0;
        List<String> rules = new ArrayList<>();
        if (!identityMatches) {
            score += 45;
            rules.add("IDENTITY_MISMATCH");
        }
        if (verificationFailures >= 2) {
            score += Math.min(30, verificationFailures * 10);
            rules.add("REPEATED_VERIFICATION_FAILURES");
        }
        if (!emailVerified) {
            score += 10;
            rules.add("EMAIL_UNVERIFIED");
        }
        if (!phoneVerified) {
            score += 10;
            rules.add("PHONE_UNVERIFIED");
        }
        if (priorDeviceApplications >= 2) {
            score += 25;
            rules.add("SHARED_DEVICE_PATTERN");
        }

        String category = score >= 60 ? "HIGH" : score >= 30 ? "MEDIUM" : "LOW";
        String decision = !identityMatches ? "MANUAL_REVIEW"
                : score >= 75 ? "MANUAL_REVIEW"
                : score >= 40 ? "ADDITIONAL_VERIFICATION_REQUIRED"
                : "VERIFIED";
        return new RiskResult(Math.min(score, 100), category, List.copyOf(rules), decision);
    }
}
