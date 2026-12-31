package com.trustshield.application;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface AuditRepository extends JpaRepository<AuditRecord,UUID> { List<AuditRecord> findTop100ByOrderByOccurredAtDesc(); List<AuditRecord> findByEntityIdOrderByOccurredAtDesc(UUID id); }
