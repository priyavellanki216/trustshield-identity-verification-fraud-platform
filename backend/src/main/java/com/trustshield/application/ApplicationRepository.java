package com.trustshield.application;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationRepository extends JpaRepository<CustomerApplication, UUID> {
    boolean existsByEmailIgnoreCase(String email);

    long countByDeviceId(String deviceId);

    Page<CustomerApplication> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String name, String email, Pageable page);

    Page<CustomerApplication> findByRiskCategoryIn(Collection<String> categories, Pageable page);

    long countByRiskCategoryIn(Collection<String> categories);

    long countByStatus(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select application from CustomerApplication application where application.id = :id")
    Optional<CustomerApplication> findByIdForUpdate(@Param("id") UUID id);
}
