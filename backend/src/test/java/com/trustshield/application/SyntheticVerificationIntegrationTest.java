package com.trustshield.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SyntheticVerificationIntegrationTest {
    @Autowired MockMvc mvc;
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void cleanSyntheticChecksPersistDecisionAndAuthenticatedAudit() throws Exception {
        String token = registerAndGetToken();
        String applicationId = submitApplication(token);

        mvc.perform(post("/api/applications/" + applicationId + "/verify")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(true, true, true, true, true, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.providerCode").value("SYNTHETIC_DEMO"))
                .andExpect(jsonPath("$.riskScore").value(0))
                .andExpect(jsonPath("$.decision").value("VERIFIED"))
                .andExpect(jsonPath("$.policyVersion").value("V1"));

        mvc.perform(get("/api/applications/" + applicationId)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VERIFIED"))
                .andExpect(jsonPath("$.riskPolicyVersion").value("V1"));
        mvc.perform(get("/api/applications/" + applicationId + "/verifications")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].applicationId").value(applicationId))
                .andExpect(jsonPath("$[0].decision").value("VERIFIED"));
        mvc.perform(get("/api/applications/" + applicationId + "/audit")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/applications/" + applicationId + "/verify")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(true, true, true, true, true, 0)))
                .andExpect(status().isConflict());
    }

    @Test
    void anySyntheticIdentityMismatchRoutesToManualReview() throws Exception {
        String token = registerAndGetToken();
        String applicationId = submitApplication(token);

        mvc.perform(post("/api/applications/" + applicationId + "/verify")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(false, true, true, true, true, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskScore").value(45))
                .andExpect(jsonPath("$.decision").value("MANUAL_REVIEW"))
                .andExpect(jsonPath("$.triggeredRules[0]").value("IDENTITY_MISMATCH"));
    }

    @Test
    void additionalVerificationCanBeRetriedAndBothAttemptsRemainInHistory() throws Exception {
        String token = registerAndGetToken();
        String applicationId = submitApplication(token);

        mvc.perform(post("/api/applications/" + applicationId + "/verify")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(true, true, true, false, true, 3)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.riskScore").value(40))
                .andExpect(jsonPath("$.decision").value("ADDITIONAL_VERIFICATION_REQUIRED"));
        mvc.perform(post("/api/applications/" + applicationId + "/verify")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(true, true, true, true, true, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.decision").value("VERIFIED"));

        mvc.perform(get("/api/applications/" + applicationId + "/verifications")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].decision").value("VERIFIED"))
                .andExpect(jsonPath("$[1].decision").value("ADDITIONAL_VERIFICATION_REQUIRED"));
    }

    @Test
    void concurrentVerificationSerializesFinalStateAndAttemptHistory() throws Exception {
        String token = registerAndGetToken();
        String applicationId = submitApplication(token);
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {
            Future<Integer> matching = workers.submit(() -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("start gate timed out");
                return mvc.perform(post("/api/applications/" + applicationId + "/verify")
                                .header("Authorization", bearer(token))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(verification(true, true, true, true, true, 0)))
                        .andReturn().getResponse().getStatus();
            });
            Future<Integer> mismatching = workers.submit(() -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("start gate timed out");
                return mvc.perform(post("/api/applications/" + applicationId + "/verify")
                                .header("Authorization", bearer(token))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(verification(false, true, true, true, true, 0)))
                        .andReturn().getResponse().getStatus();
            });

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            int matchingStatus = matching.get(20, TimeUnit.SECONDS);
            int mismatchingStatus = mismatching.get(20, TimeUnit.SECONDS);
            assertTrue(Set.of(200, 409).contains(matchingStatus));
            assertTrue(Set.of(200, 409).contains(mismatchingStatus));
            assertTrue(matchingStatus != mismatchingStatus);

            mvc.perform(get("/api/applications/" + applicationId + "/verifications")
                            .header("Authorization", bearer(token)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1));
        } finally {
            start.countDown();
            workers.shutdownNow();
        }
    }

    @Test
    void anonymousVerificationAndOutOfRangeSyntheticFailuresAreRejected() throws Exception {
        mvc.perform(post("/api/applications/00000000-0000-0000-0000-000000000001/verify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(true, true, true, true, true, 0)))
                .andExpect(status().isUnauthorized());

        String token = registerAndGetToken();
        String applicationId = submitApplication(token);
        mvc.perform(post("/api/applications/" + applicationId + "/verify")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(verification(true, true, true, true, true, 21)))
                .andExpect(status().isBadRequest());
    }

    private String registerAndGetToken() throws Exception {
        String email = UUID.randomUUID() + "@example.test";
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", "synthetic-password-2027"))))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private String submitApplication(String token) throws Exception {
        String email = UUID.randomUUID() + "@applicant.example.test";
        String content = json.writeValueAsString(Map.of(
                "fullName", "Synthetic Verification Applicant",
                "email", email,
                "phone", "+15550100",
                "address", "100 Synthetic Test Lane",
                "deviceId", "verification-device-" + UUID.randomUUID(),
                "emailVerified", true,
                "phoneVerified", true,
                "identityMatch", true,
                "verificationFailures", 0));
        MvcResult result = mvc.perform(post("/api/applications")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(content))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RECEIVED"))
                .andReturn();
        JsonNode body = json.readTree(result.getResponse().getContentAsString());
        String id = body.get("id").asText();
        assertTrue(UUID.fromString(id).version() != 0);
        return id;
    }

    private String verification(boolean name, boolean dateOfBirth, boolean address,
                                boolean email, boolean phone, int failures) throws Exception {
        return json.writeValueAsString(Map.of(
                "nameMatches", name,
                "dateOfBirthMatches", dateOfBirth,
                "addressMatches", address,
                "emailVerified", email,
                "phoneVerified", phone,
                "failedAttempts", failures));
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
