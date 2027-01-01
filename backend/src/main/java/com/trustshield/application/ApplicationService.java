package com.trustshield.application;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ApplicationService {
    private final ApplicationRepository applications;
    private final AuditRepository audit;
    private final RiskEngine engine;

    public ApplicationService(ApplicationRepository applications, AuditRepository audit, RiskEngine engine) {
        this.applications = applications;
        this.audit = audit;
        this.engine = engine;
    }

    @Transactional
    public CustomerApplication submit(OnboardingRequest request, String actor) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (applications.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An application already exists for this email");
        }

        long deviceCount = applications.countByDeviceId(request.deviceId());
        RiskResult risk = engine.evaluate(request, deviceCount);
        CustomerApplication application = applications.save(new CustomerApplication(
                request.fullName().trim(), email, request.phone(), request.address(), request.deviceId(),
                request.emailVerified(), request.phoneVerified(), request.identityMatch(), request.verificationFailures()));
        application.evaluate(risk.score(), risk.category(), String.join(",", risk.rules()), risk.decision());
        applications.save(application);
        audit.save(new AuditRecord(application.getId(), "APPLICATION_EVALUATED", actor,
                "decision=" + risk.decision() + "; score=" + risk.score() + "; rules=" + String.join("|", risk.rules())));
        return application;
    }

    public Page<CustomerApplication> list(String query, boolean flagged, Pageable pageable) {
        if (flagged) return applications.findByRiskCategoryIn(List.of("MEDIUM", "HIGH"), pageable);
        if (query != null && !query.isBlank()) {
            return applications.findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query, pageable);
        }
        return applications.findAll(pageable);
    }

    public CustomerApplication get(UUID id) {
        return applications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found"));
    }

    public List<AuditRecord> audit(UUID id) {
        return audit.findByEntityIdOrderByOccurredAtDesc(id);
    }

    public Map<String, Object> metrics() {
        long total = applications.count();
        return Map.of(
                "totalApplications", total,
                "flaggedApplications", applications.countByRiskCategoryIn(List.of("MEDIUM", "HIGH")),
                "verifiedApplications", applications.countByStatus("VERIFIED"),
                "manualReview", applications.countByStatus("MANUAL_REVIEW"));
    }
}
