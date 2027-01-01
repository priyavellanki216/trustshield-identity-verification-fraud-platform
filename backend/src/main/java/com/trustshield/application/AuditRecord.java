package com.trustshield.application;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_records")
public class AuditRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false, length = 80)
    private String action;

    @Column(nullable = false, length = 200)
    private String actor;

    @Column(nullable = false, length = 500)
    private String details;

    @Column(nullable = false)
    private Instant occurredAt = Instant.now();

    protected AuditRecord() {}

    public AuditRecord(UUID entityId, String action, String actor, String details) {
        this.entityId = entityId;
        this.action = action;
        this.actor = actor;
        this.details = details;
    }

    public UUID getId() { return id; }
    public UUID getEntityId() { return entityId; }
    public String getAction() { return action; }
    public String getActor() { return actor; }
    public String getDetails() { return details; }
    public Instant getOccurredAt() { return occurredAt; }
}
