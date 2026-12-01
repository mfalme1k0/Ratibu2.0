package com.ratibu.payment.domain;

import com.ratibu.common.domain.AggregateRoot;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Payment — actual money received from a client (ADR-006 §5, ADR-011 §5–§13,
 * ADR-012 §10 / §16, ADR-013 §3).
 *
 * <p>Independent of Booking: may reference one, but never requires one.
 * This supports both booked payments and walk-in / offline sales.
 *
 * <p>Owns:
 * <ul>
 *   <li>Shop reference (financial boundary — required)</li>
 *   <li>Amount received (must be positive)</li>
 *   <li>Payment method (CASH / MOBILE_MONEY / CARD)</li>
 *   <li>When the money was received</li>
 *   <li>Optional Booking, Client, Worker, Service references</li>
 *   <li>Overpayment amount (ADR-013 §3) — excess above amount due, never
 *       silently adjusted into client credit</li>
 * </ul>
 *
 * <p>Does not own Cash Book projection or EOD reconciliation; those react
 * to {@link PaymentCreated} (or query payments) via application services.
 */
public final class Payment extends AggregateRoot {

    private final StableId shopId;
    private final StableId bookingId;
    private final StableId clientId;
    private final StableId workerId;
    private final StableId serviceId;
    private final Money amount;
    private final Money overpaymentAmount;
    private final PaymentMethod method;
    private final Instant receivedAt;
    private final String note;
    private final Instant createdAt;

    private Payment(
            StableId id,
            StableId shopId,
            StableId bookingId,
            StableId clientId,
            StableId workerId,
            StableId serviceId,
            Money amount,
            Money overpaymentAmount,
            PaymentMethod method,
            Instant receivedAt,
            String note,
            Instant createdAt) {
        super(id);
        this.shopId = Objects.requireNonNull(shopId);
        this.bookingId = bookingId;
        this.clientId = clientId;
        this.workerId = workerId;
        this.serviceId = serviceId;
        this.amount = Objects.requireNonNull(amount);
        this.overpaymentAmount = Objects.requireNonNull(overpaymentAmount);
        this.method = Objects.requireNonNull(method);
        this.receivedAt = Objects.requireNonNull(receivedAt);
        this.note = note;
        this.createdAt = Objects.requireNonNull(createdAt);
    }

    public static Payment create(
            StableId shopId,
            StableId bookingId,
            StableId clientId,
            StableId workerId,
            StableId serviceId,
            Money amount,
            Money overpaymentAmount,
            PaymentMethod method,
            Instant receivedAt,
            String note) {
        return create(
                StableId.generate(), shopId, bookingId, clientId, workerId, serviceId,
                amount, overpaymentAmount, method, receivedAt, note, Instant.now());
    }

    public static Payment create(
            StableId id,
            StableId shopId,
            StableId bookingId,
            StableId clientId,
            StableId workerId,
            StableId serviceId,
            Money amount,
            Money overpaymentAmount,
            PaymentMethod method,
            Instant receivedAt,
            String note,
            Instant createdAt) {
        if (id == null) {
            throw new InvariantViolationException("Payment id must not be null");
        }
        if (shopId == null) {
            throw new InvariantViolationException("Payment shopId must not be null");
        }
        if (amount == null) {
            throw new InvariantViolationException("Payment amount must not be null");
        }
        if (amount.isZero() || amount.isNegative()) {
            throw new InvariantViolationException("Payment amount must be positive");
        }
        if (overpaymentAmount == null) {
            throw new InvariantViolationException("Payment overpaymentAmount must not be null");
        }
        if (overpaymentAmount.isNegative()) {
            throw new InvariantViolationException("Payment overpaymentAmount must not be negative");
        }
        if (overpaymentAmount.isGreaterThan(amount)) {
            throw new InvariantViolationException(
                    "Payment overpaymentAmount cannot exceed amount received");
        }
        if (method == null) {
            throw new InvariantViolationException("Payment method must not be null");
        }
        if (receivedAt == null) {
            throw new InvariantViolationException("Payment receivedAt must not be null");
        }
        String normalizedNote = normalizeNote(note);

        Payment payment = new Payment(
                id, shopId, bookingId, clientId, workerId, serviceId,
                amount, overpaymentAmount, method, receivedAt, normalizedNote, createdAt);
        payment.raise(new PaymentCreated(
                id, shopId, bookingId, amount, method, receivedAt, createdAt));
        return payment;
    }

    public static Payment reconstitute(
            StableId id,
            StableId shopId,
            StableId bookingId,
            StableId clientId,
            StableId workerId,
            StableId serviceId,
            Money amount,
            Money overpaymentAmount,
            PaymentMethod method,
            Instant receivedAt,
            String note,
            Instant createdAt) {
        return new Payment(
                id, shopId, bookingId, clientId, workerId, serviceId,
                amount, overpaymentAmount, method, receivedAt, note, createdAt);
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
            throw new InvariantViolationException("Payment note must be at most 1000 characters");
        }
        return trimmed;
    }

    public StableId getShopId() {
        return shopId;
    }

    public Optional<StableId> getBookingId() {
        return Optional.ofNullable(bookingId);
    }

    public Optional<StableId> getClientId() {
        return Optional.ofNullable(clientId);
    }

    public Optional<StableId> getWorkerId() {
        return Optional.ofNullable(workerId);
    }

    public Optional<StableId> getServiceId() {
        return Optional.ofNullable(serviceId);
    }

    public Money getAmount() {
        return amount;
    }

    public Money getOverpaymentAmount() {
        return overpaymentAmount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public boolean affectsPhysicalCash() {
        return method.affectsPhysicalCash();
    }

    public Instant getReceivedAt() {
        return receivedAt;
    }

    public Optional<String> getNote() {
        return Optional.ofNullable(note);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
