package com.trustshield.application;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Regression matrix checks production output against independently generated V1 reference rows. */
class RiskEngineScenarioMatrixTest {
    private static final List<Scenario> SCENARIOS = loadScenarios();
    private static final Map<String, Actual> ACTUALS = new ConcurrentHashMap<>();
    private static final Path RESULTS = Path.of("../benchmarks/risk-engine/scenario-results.csv");
    private static final Path SUMMARY = Path.of("../benchmarks/risk-engine/scenario-summary.json");

    static Stream<Arguments> scenarios() {
        return SCENARIOS.stream().map(s -> Arguments.of(s));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarios")
    void productionEngineMatchesIndependentReference(Scenario scenario) {
        RiskEngine engine = new RiskEngine();
        OnboardingRequest request = new OnboardingRequest(
                "Synthetic Applicant", "matrix@example.test", "+15550000000", "Synthetic Address",
                "synthetic-matrix-device", scenario.emailVerified, scenario.phoneVerified,
                scenario.identityMatch, scenario.verificationFailures);
        RiskResult result = engine.evaluate(request, scenario.priorDeviceApplications);
        RiskResult repeated = engine.evaluate(request, scenario.priorDeviceApplications);
        String actualRules = String.join("|", result.rules());
        boolean passed = result.score() == scenario.expectedScore
                && result.category().equals(scenario.expectedCategory)
                && result.decision().equals(scenario.expectedDecision)
                && actualRules.equals(scenario.expectedRules)
                && result.equals(repeated);
        ACTUALS.put(scenario.id, new Actual(result.score(), result.category(), result.decision(), actualRules, passed));
        assertAll(scenario.id,
                () -> assertEquals(scenario.expectedScore, result.score(), "risk score"),
                () -> assertEquals(scenario.expectedCategory, result.category(), "risk category"),
                () -> assertEquals(scenario.expectedDecision, result.decision(), "decision"),
                () -> assertEquals(scenario.expectedRules, actualRules, "triggered rule codes"),
                () -> assertEquals(result, repeated, "deterministic repeat evaluation"),
                () -> assertTrue(result.score() >= 0 && result.score() <= 100, "score cap"));
    }

    @Test
    void independentReferenceContainsExpectedCompleteCartesianProductAndHistoricalOutcomes() {
        assertEquals(504, SCENARIOS.size(), "unique cases: 2*2*2*21*3");
        assertEquals(504, SCENARIOS.stream().map(Scenario::dimensions).distinct().count(), "no duplicate inputs");
        assertEquals(64, SCENARIOS.stream().filter(s -> s.expectedDecision.equals("VERIFIED")).count());
        assertEquals(170, SCENARIOS.stream().filter(s -> s.expectedDecision.equals("ADDITIONAL_VERIFICATION_REQUIRED")).count());
        assertEquals(270, SCENARIOS.stream().filter(s -> s.expectedDecision.equals("MANUAL_REVIEW")).count());
        List<Scenario> identityMismatches = SCENARIOS.stream().filter(s -> !s.identityMatch).toList();
        assertEquals(252, identityMismatches.size());
        assertTrue(identityMismatches.stream().allMatch(s -> s.expectedDecision.equals("MANUAL_REVIEW")));
        assertTrue(SCENARIOS.stream().filter(s -> s.verificationFailures == 20)
                .allMatch(s -> !s.expectedRules.contains("REPEATED_VERIFICATION_FAILURES") || s.expectedScore <= 100));
    }

    @AfterAll
    static void writeActualEvidence() throws IOException {
        Path resultsPath = RESULTS.toAbsolutePath().normalize();
        Path summaryPath = SUMMARY.toAbsolutePath().normalize();
        Files.createDirectories(resultsPath.getParent());
        List<Scenario> sorted = new ArrayList<>(SCENARIOS);
        sorted.sort(Comparator.comparing(Scenario::id));
        StringBuilder csv = new StringBuilder("scenario_id,email_verified,phone_verified,identity_match,verification_failures,prior_device_applications,expected_score,actual_score,expected_category,actual_category,expected_decision,actual_decision,expected_rules,actual_rules,passed\n");
        long passed = 0;
        for (Scenario s : sorted) {
            Actual a = ACTUALS.get(s.id);
            if (a != null && a.passed) passed++;
            csv.append(s.id).append(',').append(s.emailVerified).append(',').append(s.phoneVerified).append(',')
                    .append(s.identityMatch).append(',').append(s.verificationFailures).append(',')
                    .append(s.priorDeviceApplications).append(',').append(s.expectedScore).append(',')
                    .append(a == null ? "NOT_RUN" : a.score).append(',').append(s.expectedCategory).append(',')
                    .append(a == null ? "NOT_RUN" : a.category).append(',').append(s.expectedDecision).append(',')
                    .append(a == null ? "NOT_RUN" : a.decision).append(',').append(s.expectedRules).append(',')
                    .append(a == null ? "NOT_RUN" : a.rules).append(',').append(a != null && a.passed).append('\n');
        }
        Files.writeString(resultsPath, csv);
        long verified = ACTUALS.values().stream().filter(a -> a.decision.equals("VERIFIED")).count();
        long additional = ACTUALS.values().stream().filter(a -> a.decision.equals("ADDITIONAL_VERIFICATION_REQUIRED")).count();
        long manual = ACTUALS.values().stream().filter(a -> a.decision.equals("MANUAL_REVIEW")).count();
        long mismatches = SCENARIOS.stream().filter(s -> !s.identityMatch).filter(s -> {
            Actual a = ACTUALS.get(s.id); return a != null && a.decision.equals("MANUAL_REVIEW");
        }).count();
        String json = "{\n  \"policy\": \"V1 synthetic deterministic rules\",\n  \"scenario_count\": " + SCENARIOS.size()
                + ",\n  \"actual_results_written\": " + ACTUALS.size() + ",\n  \"passed\": " + passed
                + ",\n  \"failed_or_unrun\": " + (SCENARIOS.size() - passed)
                + ",\n  \"decision_counts\": {\"VERIFIED\": " + verified + ", \"ADDITIONAL_VERIFICATION_REQUIRED\": " + additional + ", \"MANUAL_REVIEW\": " + manual + "}"
                + ",\n  \"identity_mismatch_scenarios\": 252,\n  \"identity_mismatch_manual_review_actual\": " + mismatches
                + ",\n  \"limitation\": \"Rules-only synthetic unit validation; not fraud accuracy, API/database, browser, or production validation.\"\n}\n";
        Files.writeString(summaryPath, json);
    }

    private static List<Scenario> loadScenarios() {
        Path input = Path.of("../benchmarks/risk-engine/scenario-inputs.csv");
        try {
            List<String> lines = Files.readAllLines(input);
            if (lines.size() < 2) throw new IllegalStateException("Scenario fixture is empty: " + input.toAbsolutePath());
            List<Scenario> scenarios = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String[] c = lines.get(i).split(",", -1);
                if (c.length != 10) throw new IllegalStateException("Malformed scenario CSV row " + (i + 1));
                scenarios.add(new Scenario(c[0], Boolean.parseBoolean(c[1]), Boolean.parseBoolean(c[2]),
                        Boolean.parseBoolean(c[3]), Integer.parseInt(c[4]), Integer.parseInt(c[5]),
                        Integer.parseInt(c[6]), c[7], c[8], c[9]));
            }
            return List.copyOf(scenarios);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private record Scenario(String id, boolean emailVerified, boolean phoneVerified, boolean identityMatch,
                            int verificationFailures, int priorDeviceApplications, int expectedScore,
                            String expectedCategory, String expectedDecision, String expectedRules) {
        String dimensions() { return emailVerified + "," + phoneVerified + "," + identityMatch + "," + verificationFailures + "," + priorDeviceApplications; }
        @Override public String toString() { return id; }
    }
    private record Actual(int score, String category, String decision, String rules, boolean passed) {}
}
