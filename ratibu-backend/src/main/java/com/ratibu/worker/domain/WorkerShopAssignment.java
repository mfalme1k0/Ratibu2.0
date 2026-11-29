package com.ratibu.worker.domain;

import com.ratibu.common.domain.AggregateRoot;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;

import java.time.Instant;
import java.util.Objects;

/**
 * Worker → Shop assignment aggregate root (ADR-004 §8, ADR-013 §8.6).
 *
 * <p>Deliberately a separate aggregate rather than a collection on
 * {@link Worker}: the Worker javadoc calls out shop assignments as
 * "not owned here", so assignment lifecycle, revocation and audit live
 * independently of Worker lifecycle. Cross-aggregate invariants (Worker
 * and Shop share the same Business, both active) belong in the
 * application layer — see {@code AssignWorkerToShopService}.
 */
public final class WorkerShopAssignment extends AggregateRoot {

    private final StableId workerId;
    private final StableId shopId;
    private final Instant assignedAt;

    private WorkerShopAssignment(
            StableId id, StableId workerId, StableId shopId, Instant assignedAt) {
        super(id);
        this.workerId = Objects.requireNonNull(workerId);
        this.shopId = Objects.requireNonNull(shopId);
        this.assignedAt = Objects.requireNonNull(assignedAt);
    }

    public static WorkerShopAssignment create(StableId workerId, StableId shopId) {
        return create(StableId.generate(), workerId, shopId, Instant.now());
    }

    public static WorkerShopAssignment create(
            StableId id, StableId workerId, StableId shopId, Instant assignedAt) {
        if (id == null) {
            throw new InvariantViolationException("WorkerShopAssignment id must not be null");
        }
        if (workerId == null) {
            throw new InvariantViolationException("workerId must not be null");
        }
        if (shopId == null) {
            throw new InvariantViolationException("shopId must not be null");
        }
        WorkerShopAssignment assignment =
                new WorkerShopAssignment(id, workerId, shopId, assignedAt);
        assignment.raise(new WorkerShopAssignmentCreated(id, workerId, shopId, assignedAt));
        return assignment;
    }

    public static WorkerShopAssignment reconstitute(
            StableId id, StableId workerId, StableId shopId, Instant assignedAt) {
        return new WorkerShopAssignment(id, workerId, shopId, assignedAt);
    }

    public StableId getWorkerId() { return workerId; }
    public StableId getShopId()   { return shopId; }
    public Instant getAssignedAt() { return assignedAt; }
}
