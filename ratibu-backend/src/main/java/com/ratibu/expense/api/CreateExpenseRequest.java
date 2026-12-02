package com.ratibu.expense.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateExpenseRequest(
        @Size(max = 36, message = "expenseId must be a UUID string")
        String expenseId,

        @NotBlank(message = "shopId is required")
        @Size(max = 36, message = "shopId must be a UUID string")
        String shopId,

        @Size(max = 36, message = "workerId must be a UUID string")
        String workerId,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", inclusive = true, message = "amount must be positive")
        BigDecimal amount,

        @NotBlank(message = "category is required")
        @Size(max = 32, message = "category is too long")
        String category,

        @NotBlank(message = "method is required")
        @Size(max = 16, message = "method is too long")
        String method,

        @NotNull(message = "incurredAt is required")
        Instant incurredAt,

        @Size(max = 1000, message = "note must be at most 1000 characters")
        String note
) {
}
