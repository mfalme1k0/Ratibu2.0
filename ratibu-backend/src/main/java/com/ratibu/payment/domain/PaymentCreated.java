package com.ratibu.payment.domain;

import com.ratibu.common.domain.DomainEvent;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public final class PaymentCreated implements DomainEvent {

    private final StableId paymentId;
    private final StableId shopId;
    private final StableId bookingId;
    private final Money amount;
    private final PaymentMethod method;
    private final Instant receivedAt;
    private final Instant occurredAt;

    public PaymentCreated(
            StableId paymentId,
            StableId shopId,
            StableId bookingId,
            Money amount,
            PaymentMethod method,
            Instant receivedAt,
            Instant occurredAt) {
        this.paymentId = Objects.requireNonNull(paymentId);
        this.shopId = Objects.requireNonNull(shopId);
        this.bookingId = bookingId;
        this.amount = Objects.requireNonNull(amount);
        this.method = Objects.requireNonNull(method);
        this.receivedAt = Objects.requireNonNull(receivedAt);
        this.occurredAt = Objects.requireNonNull(occurredAt);
    }

    public StableId paymentId() {
        return paymentId;
    }

    public StableId shopId() {
        return shopId;
    }

    public Optional<StableId> bookingId() {
        return Optional.ofNullable(bookingId);
    }

    public Money amount() {
        return amount;
    }

    public PaymentMethod method() {
        return method;
    }

    public Instant receivedAt() {
        return receivedAt;
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }
}
