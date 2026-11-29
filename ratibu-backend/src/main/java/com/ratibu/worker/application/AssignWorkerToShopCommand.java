package com.ratibu.worker.application;

public record AssignWorkerToShopCommand(
        String businessId,
        String workerId,
        String shopId) {
}
