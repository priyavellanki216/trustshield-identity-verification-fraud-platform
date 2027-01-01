package com.trustshield.application;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApplicationService {
    private static final String POLICY_VERSION = "V1";
    private static final Set<String> VERIFIABLE_STATES = Set.of("RECEIVED", "ADDITIONAL_VERIFICATION_REQUIRED");

    private final ApplicationRepository applications;
    private final AuditRepository audit;
    private final VerificationResultRepository verificationResults;
    private final RiskEngine engine;

    public ApplicationService(ApplicationRepository applications, AuditRepository audit,
                              VerificationResultRepository verificationResults, RiskEngine engine) {
        this.applications = applications;
        this.audit = audit;
        this.verificationResults = verificationResults;
        this.engine = engine;
    }

    @Transactional
    public CustomerApplication submit(OnboardingRequest request, String actor) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (applications.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An application already exists for this email");
        }
        CustomerApplication application = applications.save(new CustomerApplication(
                request.fullName().trim(), email, request.phone(), request.address(), request.deviceId(),
                request.emailVerified(), request.phoneVerified(), request.identityMatch(), request.verificationFailures()));
        audit.save(new AuditRecord(application.getId(), "APPLICATION_SUBMITTED", actor,
                "status=RECEIVED; source=synthetic-demo"));
        return application;
    }

    @Transactional
    public VerificationResponse verify(UUID id, SyntheticVerificationRequest request, String actor) {
        CustomerApplication application = applications.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
        if (!VERIFIABLE_STATES.contains(application.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Verification is not allowed from application state " + application.getStatus());
        }

        long priorDeviceApplications = Math.max(0, applications.countByDeviceId(application.getDeviceId()) - 1);
        RiskResult risk = engine.evaluate(request.identityMatches(), request.emailVerified(),
                request.phoneVerified(), request.failedAttempts(), priorDeviceApplications);
        application.completeVerification(request, risk, POLICY_VERSION);
        applications.save(application);

        VerificationResultRecord result = verificationResults.save(
                new VerificationResultRecord(application.getId(), request, risk, POLICY_VERSION));
        audit.save(new AuditRecord(application.getId(), "SYNTHETIC_VERIFICATION_COMPLETED", actor,
                "provider=SYNTHETIC_DEMO; decision=" + risk.decision() + "; score=" + risk.score()
                        + "; policy=" + POLICY_VERSION + "; rules=" + String.join("|", risk.rules())));
        return result.toResponse();
    }

    @Transactional(readOnly = true)
    public Page<CustomerApplication> list(String query, boolean flagged, Pageable pageable) {
        if (flagged) return applications.findByRiskCategoryIn(List.of("MEDIUM", "HIGH"), pageable);
        if (query != null && !query.isBlank()) {
            return applications.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query, pageable);
        }
        return applications.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public CustomerApplication get(UUID id) {
        return applications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    @Transactional(readOnly = true)
    public List<VerificationResponse> verificationHistory(UUID id) {
        get(id);
        return verificationResults.findByApplicationIdOrderByEvaluatedAtDesc(id).stream()
                .map(VerificationResultRecord::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AuditRecord> audit(UUID id) {
        return audit.findByEntityIdOrderByOccurredAtDesc(id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> metrics() {
        long total = applications.count();
        return Map.of(
                "totalApplications", total,
                "flaggedApplications", applications.countByRiskCategoryIn(List.of("MEDIUM", "HIGH")),
                "verifiedApplications", applications.countByStatus("VERIFIED"),
                "manualReview", applications.countByStatus("MANUAL_REVIEW"));
    }
}
