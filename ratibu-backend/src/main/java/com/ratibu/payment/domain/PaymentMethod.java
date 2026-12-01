package com.ratibu.payment.domain;

/**
 * How money was received (ADR-011 §9–§13, ADR-012 §10).
 *
 * <p>{@link #CASH} affects physical cash and therefore the Cash Book.
 * {@link #MOBILE_MONEY} and {@link #CARD} contribute to payments received
 * but do not increase physical cash on hand.
 */
public enum PaymentMethod {
    CASH,
    MOBILE_MONEY,
    CARD;

    public boolean affectsPhysicalCash() {
        return this == CASH;
    }
}
