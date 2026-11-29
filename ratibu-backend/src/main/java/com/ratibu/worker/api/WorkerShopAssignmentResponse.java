package com.ratibu.worker.api;

import com.ratibu.worker.application.AssignWorkerToShopResult;

import java.time.Instant;

public record WorkerShopAssignmentResponse(
        String assignmentId,
        String workerId,
        String shopId,
        Instant assignedAt,
        boolean alreadyExisted) {

    public static WorkerShopAssignmentResponse from(AssignWorkerToShopResult result) {
        return new WorkerShopAssignmentResponse(
                result.assignmentId(),
                result.workerId(),
                result.shopId(),
                result.assignedAt(),
                result.alreadyExisted());
    }
}
