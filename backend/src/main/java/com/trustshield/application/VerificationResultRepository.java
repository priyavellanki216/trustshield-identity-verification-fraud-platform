package com.trustshield.application;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationResultRepository extends JpaRepository<VerificationResultRecord, UUID> {
    List<VerificationResultRecord> findByApplicationIdOrderByEvaluatedAtDesc(UUID applicationId);
}
