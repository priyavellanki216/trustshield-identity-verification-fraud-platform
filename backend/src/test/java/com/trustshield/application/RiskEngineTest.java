package com.trustshield.application;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiskEngineTest {
    private final RiskEngine engine = new RiskEngine();

    @Test
    void cleanVerifiedApplicantGetsLowRisk() {
        OnboardingRequest request = new OnboardingRequest("Ada Example", "ada@example.test", "+15550000000",
                "1 Example Way", "device-a", true, true, true, 0);
        RiskResult result = engine.evaluate(request, 0);
        assertEquals(0, result.score());
        assertEquals("LOW", result.category());
        assertEquals("VERIFIED", result.decision());
    }

    @Test
    void identityMismatchRoutesForManualReview() {
        OnboardingRequest request = new OnboardingRequest("Ada Example", "ada@example.test", "+15550000000",
                "1 Example Way", "device-a", true, true, false, 0);
        RiskResult result = engine.evaluate(request, 0);
        assertTrue(result.rules().contains("IDENTITY_MISMATCH"));
        assertEquals("MANUAL_REVIEW", result.decision());
    }

    @Test
    void repeatedFailuresAndSharedDeviceIncreaseRisk() {
        OnboardingRequest request = new OnboardingRequest("Ada Example", "ada@example.test", "+15550000000",
                "1 Example Way", "device-a", false, false, true, 3);
        RiskResult result = engine.evaluate(request, 2);
        assertEquals(75, result.score());
        assertEquals("HIGH", result.category());
        assertEquals("MANUAL_REVIEW", result.decision());
    }

    @Test
    void simulatedProviderChecksUseSameVersionOnePolicyAsLegacyMatrixInput() {
        OnboardingRequest legacy = new OnboardingRequest("Ada Example", "ada@example.test", "+15550000000",
                "1 Example Way", "device-a", false, true, false, 4);
        RiskResult legacyResult = engine.evaluate(legacy, 2);
        RiskResult workflowResult = engine.evaluate(false, false, true, 4, 2);
        assertEquals(legacyResult, workflowResult);
    }

    @Test
    void negativeFailedAttemptsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> engine.evaluate(true, true, true, -1, 0));
    }
}
