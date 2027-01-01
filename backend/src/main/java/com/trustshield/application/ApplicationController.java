package com.trustshield.application;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ApplicationController {
    private final ApplicationService service;
    public ApplicationController(ApplicationService service) { this.service = service; }

    @PostMapping("/applications")
    public CustomerApplication create(@Valid @RequestBody OnboardingRequest request, Authentication authentication) {
        return service.submit(request, authentication.getName());
    }

    @GetMapping("/applications")
    public Page<CustomerApplication> list(@RequestParam(required = false) String q,
                                          @RequestParam(defaultValue = "false") boolean flagged,
                                          @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.list(q, flagged, pageable);
    }

    @GetMapping("/applications/{id}")
    public CustomerApplication get(@PathVariable UUID id) { return service.get(id); }

    // This endpoint remains a known no-op in this milestone; it is not a verification result.
    @PostMapping("/applications/{id}/verify")
    public CustomerApplication verify(@PathVariable UUID id) { return service.get(id); }

    @GetMapping("/applications/{id}/audit")
    public List<AuditRecord> audit(@PathVariable UUID id) { service.get(id); return service.audit(id); }

    @GetMapping("/dashboard/metrics")
    public Map<String, Object> metrics() { return service.metrics(); }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "disclaimer", "Synthetic-data demonstration; identity checks are simulated.");
    }
}
