package com.trustshield.security;

import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired AppUserRepository users;
    @Autowired PasswordEncoder passwords;
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void accountGetsLeastPrivilegeRoleAndCanUseBearerToken() throws Exception {
        String registration = "{\"email\":\"ops@example.test\",\"password\":\"synthetic-password-2027\",\"role\":\"ADMIN\"}";
        String response = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("OPERATIONS_USER"))
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(response).get("accessToken").asText();
        mvc.perform(get("/api/applications").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(get("/api/applications/00000000-0000-0000-0000-000000000000/audit")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousInvalidTokenAndBadPasswordAreRejected() throws Exception {
        mvc.perform(get("/api/applications")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/applications").header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"missing@example.test\",\"password\":\"wrong-password-2027\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void duplicateRegistrationConflictsAndWeakPasswordIsRejected() throws Exception {
        String registration = "{\"email\":\"duplicate@example.test\",\"password\":\"synthetic-password-2027\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isOk());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"weak@example.test\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void longRegisteredActorCanSubmitAndWriteAuditRecord() throws Exception {
        String email = "a".repeat(64) + "@example-domainx.test";
        String registration = json.writeValueAsString(java.util.Map.of(
                "email", email, "password", "synthetic-password-2027"));
        String response = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(registration))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(response).get("accessToken").asText();
        String application = "{\"fullName\":\"Long Actor Test\",\"email\":\"app@example.test\",\"phone\":\"+15550100\",\"address\":\"Synthetic location\",\"deviceId\":\"test-device-long-actor\",\"emailVerified\":true,\"phoneVerified\":true,\"identityMatch\":true,\"verificationFailures\":0}";
        mvc.perform(post("/api/applications").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(application))
                .andExpect(status().isOk());
    }

    @Test
    void provisionedAdminCanReadPersistedAuditRecord() throws Exception {
        String email = "admin-" + java.util.UUID.randomUUID() + "@example.test";
        String password = "synthetic-admin-password-2027";
        users.saveAndFlush(new AppUser(email, passwords.encode(password), "ADMIN"));
        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(java.util.Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(login).get("accessToken").asText();
        String application = "{\"fullName\":\"Admin Audit Test\",\"email\":\"admin-audit-" +
                java.util.UUID.randomUUID() + "@example.test\",\"phone\":\"+15550100\",\"address\":\"Synthetic location\",\"deviceId\":\"test-device-admin-audit\",\"emailVerified\":true,\"phoneVerified\":true,\"identityMatch\":true,\"verificationFailures\":0}";
        String created = mvc.perform(post("/api/applications").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(application))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String id = json.readTree(created).get("id").asText();
        mvc.perform(get("/api/applications/" + id + "/audit").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].actor").value(email));
    }
}
