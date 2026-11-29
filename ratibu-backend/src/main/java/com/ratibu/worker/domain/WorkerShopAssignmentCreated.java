package com.ratibu.worker.domain;

import com.ratibu.common.domain.DomainEvent;
import com.ratibu.common.domain.StableId;

import java.time.Instant;

public record WorkerShopAssignmentCreated(
        StableId assignmentId,
        StableId workerId,
        StableId shopId,
        Instant assignedAt) implements DomainEvent {

    @Override
    public Instant occurredAt() {
        return assignedAt;
    }
}