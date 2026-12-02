package com.ratibu.expense.domain;

import com.ratibu.common.domain.DomainEvent;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;

import java.time.Instant;
import java.util.Objects;

public final class ExpenseCreated implements DomainEvent {

    private final StableId expenseId;
    private final StableId shopId;
    private final Money amount;
    private final ExpenseCategory category;
    private final ExpenseMethod method;
    private final Instant incurredAt;
    private final Instant occurredAt;

    public ExpenseCreated(
            StableId expenseId,
            StableId shopId,
            Money amount,
            ExpenseCategory category,
            ExpenseMethod method,
            Instant incurredAt,
            Instant occurredAt) {
        this.expenseId = Objects.requireNonNull(expenseId);
        this.shopId = Objects.requireNonNull(shopId);
        this.amount = Objects.requireNonNull(amount);
        this.category = Objects.requireNonNull(category);
        this.method = Objects.requireNonNull(method);
        this.incurredAt = Objects.requireNonNull(incurredAt);
        this.occurredAt = Objects.requireNonNull(occurredAt);
    }

    public StableId expenseId() {
        return expenseId;
    }

    public StableId shopId() {
        return shopId;
    }

    public Money amount() {
        return amount;
    }

    public ExpenseCategory category() {
        return category;
    }

    public ExpenseMethod method() {
        return method;
    }

    public Instant incurredAt() {
        return incurredAt;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }
}
