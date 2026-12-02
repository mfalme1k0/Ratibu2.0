package com.ratibu.expense.domain;

import com.ratibu.common.domain.AggregateRoot;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Expense — money spent by the business (ADR-011 §21–§22, ADR-012 §12 / §16).
 *
 * <p>Distinct from Payment (client money in). Owns amount, category, payment method,
 * shop boundary, and when the spend was incurred. Cash expenses reduce physical cash;
 * Cash Book / EOD react to {@link ExpenseCreated}, they are not owned here.
 */
public final class Expense extends AggregateRoot {

    private final StableId shopId;
    private final StableId workerId;
    private final Money amount;
    private final ExpenseCategory category;
    private final ExpenseMethod method;
    private final Instant incurredAt;
    private final String note;
    private final Instant createdAt;

    private Expense(
            StableId id,
            StableId shopId,
            StableId workerId,
            Money amount,
            ExpenseCategory category,
            ExpenseMethod method,
            Instant incurredAt,
            String note,
            Instant createdAt) {
        super(id);
        this.shopId = Objects.requireNonNull(shopId);
        this.workerId = workerId;
        this.amount = Objects.requireNonNull(amount);
        this.category = Objects.requireNonNull(category);
        this.method = Objects.requireNonNull(method);
        this.incurredAt = Objects.requireNonNull(incurredAt);
        this.note = note;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Expense create(
            StableId id,
            StableId shopId,
            StableId workerId,
            Money amount,
            ExpenseCategory category,
            ExpenseMethod method,
            Instant incurredAt,
            String note,
            Instant createdAt) {
        if (id == null) {
            throw new InvariantViolationException("Expense id must not be null");
        }
        if (shopId == null) {
            throw new InvariantViolationException("Expense shopId must not be null");
        }
        if (amount == null) {
            throw new InvariantViolationException("Expense amount must not be null");
        }
        if (amount.isZero() || amount.isNegative()) {
            throw new InvariantViolationException("Expense amount must be positive");
        }
        if (category == null) {
            throw new InvariantViolationException("Expense category must not be null");
        }
        if (method == null) {
            throw new InvariantViolationException("Expense method must not be null");
        }
        if (incurredAt == null) {
            throw new InvariantViolationException("Expense incurredAt must not be null");
        }
        String normalizedNote = normalizeNote(note);

        Expense expense = new Expense(
                id, shopId, workerId, amount, category, method, incurredAt, normalizedNote, createdAt);
        expense.raise(new ExpenseCreated(
                id, shopId, amount, category, method, incurredAt, createdAt));
        return expense;
    }

    public static Expense reconstitute(
            StableId id,
            StableId shopId,
            StableId workerId,
            Money amount,
            ExpenseCategory category,
            ExpenseMethod method,
            Instant incurredAt,
            String note,
            Instant createdAt) {
        return new Expense(
                id, shopId, workerId, amount, category, method, incurredAt, note, createdAt);
    }

    private static String normalizeNote(String note) {
        if (note == null) {
            return null;
        }
        String trimmed = note.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() > 1000) {
            throw new InvariantViolationException("Expense note must be at most 1000 characters");
        }
        return trimmed;
    }

    public StableId getShopId() {
        return shopId;
    }

    public Optional<StableId> getWorkerId() {
        return Optional.ofNullable(workerId);
    }

    public Money getAmount() {
        return amount;
    }

    public ExpenseCategory getCategory() {
        return category;
    }

    public ExpenseMethod getMethod() {
        return method;
    }

    public boolean affectsPhysicalCash() {
        return method.affectsPhysicalCash();
    }

    public Instant getIncurredAt() {
        return incurredAt;
    }

    public Optional<String> getNote() {
        return Optional.ofNullable(note);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
