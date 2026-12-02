package com.ratibu.expense.domain;

/**
 * How the expense was paid (ADR-011 §21 / §24).
 *
 * <p>{@link #CASH} reduces physical cash (Cash Out). Other methods affect
 * financial records without changing physical cash on hand.
 */
public enum ExpenseMethod {
    CASH,
    MOBILE_MONEY,
    CARD;

    public boolean affectsPhysicalCash() {
        return this == CASH;
    }
}
