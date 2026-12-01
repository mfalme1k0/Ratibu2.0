package com.ratibu.payment.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record CreatePaymentRequest(
        @Size(max = 36, message = "paymentId must be a UUID string")
        String paymentId,

        @NotBlank(message = "shopId is required")
        @Size(max = 36, message = "shopId must be a UUID string")
        String shopId,

        @Size(max = 36, message = "bookingId must be a UUID string")
        String bookingId,

        @Size(max = 36, message = "clientId must be a UUID string")
        String clientId,

        @Size(max = 36, message = "workerId must be a UUID string")
        String workerId,

        @Size(max = 36, message = "serviceId must be a UUID string")
        String serviceId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", inclusive = true, message = "amount must be positive")
        BigDecimal amount,

        @NotBlank(message = "method is required")
        @Size(max = 16, message = "method is too long")
        String method,

        @NotNull(message = "receivedAt is required")
        Instant receivedAt,

        @Size(max = 1000, message = "note must be at most 1000 characters")
        String note
) {
}
