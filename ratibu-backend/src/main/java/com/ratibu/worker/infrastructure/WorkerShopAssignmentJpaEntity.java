package com.ratibu.worker.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "worker_shop_assignment")
public class WorkerShopAssignmentJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "worker_id", nullable = false, updatable = false)
    private UUID workerId;

    @Column(name = "shop_id", nullable = false, updatable = false)
    private UUID shopId;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    protected WorkerShopAssignmentJpaEntity() {
    }

    public WorkerShopAssignmentJpaEntity(
            UUID id, UUID workerId, UUID shopId, Instant assignedAt) {
        this.id = id;
        this.workerId = workerId;
        this.shopId = shopId;
        this.assignedAt = assignedAt;
    }

    public UUID getId() { return id; }
    public UUID getWorkerId() { return workerId; }
    public UUID getShopId() { return shopId; }
    public Instant getAssignedAt() { return assignedAt; }
}
