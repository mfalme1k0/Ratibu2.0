package com.ratibu.worker.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignWorkerToShopRequest(
        @NotBlank(message = "shopId is required")
        @Size(max = 36, message = "shopId must be a UUID string")
        String shopId) {
}
