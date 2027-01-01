package com.trustshield.application;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "verification_results")
public class VerificationResultRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "application_id", nullable = false)
    private UUID applicationId;

    @Column(name = "provider_code", nullable = false, length = 40)
    private String providerCode;

    @Column(name = "name_match", nullable = false)
    private boolean nameMatch;

    @Column(name = "date_of_birth_match", nullable = false)
    private boolean dateOfBirthMatch;

    @Column(name = "address_match", nullable = false)
    private boolean addressMatch;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "phone_verified", nullable = false)
    private boolean phoneVerified;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "risk_category", nullable = false, length = 40)
    private String riskCategory;

    @Column(nullable = false, length = 40)
    private String decision;

    @Column(name = "triggered_rules", nullable = false, length = 1000)
    private String triggeredRules;

    @Column(name = "policy_version", nullable = false, length = 20)
    private String policyVersion;

    @Column(name = "evaluated_at", nullable = false)
    private Instant evaluatedAt = Instant.now();

    protected VerificationResultRecord() {}

    public VerificationResultRecord(UUID applicationId, SyntheticVerificationRequest request,
                                    RiskResult risk, String policyVersion) {
        this.applicationId = applicationId;
        this.providerCode = "SYNTHETIC_DEMO";
        this.nameMatch = request.nameMatches();
        this.dateOfBirthMatch = request.dateOfBirthMatches();
        this.addressMatch = request.addressMatches();
        this.emailVerified = request.emailVerified();
        this.phoneVerified = request.phoneVerified();
        this.failedAttempts = request.failedAttempts();
        this.riskScore = risk.score();
        this.riskCategory = risk.category();
        this.decision = risk.decision();
        this.triggeredRules = String.join(",", risk.rules());
        this.policyVersion = policyVersion;
    }

    public VerificationResponse toResponse() {
        List<String> rules = triggeredRules == null || triggeredRules.isBlank()
                ? List.of() : Arrays.asList(triggeredRules.split(","));
        return new VerificationResponse(id, applicationId, providerCode, nameMatch, dateOfBirthMatch,
                addressMatch, emailVerified, phoneVerified, failedAttempts, riskScore, riskCategory,
                decision, List.copyOf(rules), policyVersion, evaluatedAt);
    }

    public UUID getId() { return id; }
    public UUID getApplicationId() { return applicationId; }
    public Instant getEvaluatedAt() { return evaluatedAt; }
}
