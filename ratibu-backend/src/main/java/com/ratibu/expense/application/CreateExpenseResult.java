package com.ratibu.expense.application;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateExpenseResult(
        String expenseId,
        String shopId,
        String workerId,
        BigDecimal amount,
        String category,
        String method,
        boolean affectsPhysicalCash,
        Instant incurredAt,
        String note,
        Instant createdAt,
        boolean alreadyExisted
) {
}
