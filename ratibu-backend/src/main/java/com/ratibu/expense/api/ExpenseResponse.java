package com.ratibu.expense.api;

import com.ratibu.expense.application.CreateExpenseResult;

import java.math.BigDecimal;
import java.time.Instant;

public record ExpenseResponse(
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
    public static ExpenseResponse from(CreateExpenseResult result) {
        return new ExpenseResponse(
                result.expenseId(),
                result.shopId(),
                result.workerId(),
                result.amount(),
                result.category(),
                result.method(),
                result.affectsPhysicalCash(),
                result.incurredAt(),
                result.note(),
                result.createdAt(),
                result.alreadyExisted());
    }
}
