package com.ratibu.expense.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public record CreateExpenseCommand(
        Optional<String> expenseId,
        String shopId,
        Optional<String> workerId,
        BigDecimal amount,
        String category,
        String method,
        Instant incurredAt,
        Optional<String> note
) {
}
