package com.ratibu.worker.application;

import java.time.Instant;

public record AssignWorkerToShopResult(
        String assignmentId,
        String workerId,
        String shopId,
        Instant assignedAt,
        boolean alreadyExisted) {
}
