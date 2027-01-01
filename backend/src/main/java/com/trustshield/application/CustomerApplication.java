package com.trustshield.application;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "customer_applications", indexes = {
        @Index(name = "idx_application_status", columnList = "status"),
        @Index(name = "idx_application_device", columnList = "device_id")
})
public class CustomerApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 200)
    private String email;

    @Column(nullable = false, length = 32)
    private String phone;

    @Column(nullable = false, length = 240)
    private String address;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(nullable = false, length = 40)
    private String status = "RECEIVED";

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "phone_verified", nullable = false)
    private boolean phoneVerified;

    @Column(name = "identity_match", nullable = false)
    private boolean identityMatch;

    @Column(name = "verification_failures", nullable = false)
    private int verificationFailures;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Column(name = "risk_category", nullable = false, length = 40)
    private String riskCategory = "LOW";

    @Column(name = "risk_reasons", length = 1000)
    private String riskReasons = "";

    @Column(name = "risk_policy_version", nullable = false, length = 20)
    private String riskPolicyVersion = "V1";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected CustomerApplication() {}

    public CustomerApplication(String fullName, String email, String phone, String address, String deviceId,
                               boolean emailVerified, boolean phoneVerified, boolean identityMatch,
                               int verificationFailures) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.deviceId = deviceId;
        this.emailVerified = emailVerified;
        this.phoneVerified = phoneVerified;
        this.identityMatch = identityMatch;
        this.verificationFailures = verificationFailures;
    }

    public void completeVerification(SyntheticVerificationRequest request, RiskResult risk, String policyVersion) {
        this.emailVerified = request.emailVerified();
        this.phoneVerified = request.phoneVerified();
        this.identityMatch = request.identityMatches();
        this.verificationFailures = request.failedAttempts();
        this.riskScore = risk.score();
        this.riskCategory = risk.category();
        this.riskReasons = String.join(",", risk.rules());
        this.riskPolicyVersion = policyVersion;
        this.status = risk.decision();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void beforeUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getDeviceId() { return deviceId; }
    public String getStatus() { return status; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isPhoneVerified() { return phoneVerified; }
    public boolean isIdentityMatch() { return identityMatch; }
    public int getVerificationFailures() { return verificationFailures; }
    public int getRiskScore() { return riskScore; }
    public String getRiskCategory() { return riskCategory; }
    public String getRiskReasons() { return riskReasons; }
    public String getRiskPolicyVersion() { return riskPolicyVersion; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
