package com.ratibu.payment.domain;

import com.ratibu.common.domain.DomainEvent;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    private final StableId shopId = StableId.fromString("11111111-1111-1111-1111-111111111111");
    private final Money amount = Money.of(new BigDecimal("500.00"));
    private final Instant when = Instant.parse("2026-12-01T10:15:00Z");

    @Test
    void create_raisesPaymentCreated_andRecordsCashMethod() {
        Payment p = Payment.create(
                shopId, null, null, null, null,
                amount, Money.zero(), PaymentMethod.CASH, when, null);

        assertEquals(amount, p.getAmount());
        assertEquals(PaymentMethod.CASH, p.getMethod());
        assertTrue(p.affectsPhysicalCash());
        assertTrue(p.getBookingId().isEmpty());
        assertEquals(Money.zero(), p.getOverpaymentAmount());

        List<DomainEvent> events = p.pullDomainEvents();
        assertEquals(1, events.size());
        assertInstanceOf(PaymentCreated.class, events.getFirst());
    }

    @Test
    void mobileMoney_doesNotAffectPhysicalCash() {
        Payment p = Payment.create(
                shopId, null, null, null, null,
                amount, Money.zero(), PaymentMethod.MOBILE_MONEY, when, "mpesa");

        assertFalse(p.affectsPhysicalCash());
        assertEquals("mpesa", p.getNote().orElseThrow());
    }

    @Test
    void create_rejectsZeroOrNegativeAmount() {
        assertThrows(InvariantViolationException.class,
                () -> Payment.create(shopId, null, null, null, null,
                        Money.zero(), Money.zero(), PaymentMethod.CASH, when, null));
        assertThrows(InvariantViolationException.class,
                () -> Payment.create(shopId, null, null, null, null,
                        Money.of(new BigDecimal("-1")), Money.zero(), PaymentMethod.CASH, when, null));
    }

    @Test
    void create_rejectsOverpaymentExceedingAmount() {
        assertThrows(InvariantViolationException.class,
                () -> Payment.create(shopId, null, null, null, null,
                        amount, Money.of(new BigDecimal("600")), PaymentMethod.CASH, when, null));
    }

    @Test
    void create_withBookingAndOverpayment() {
        StableId bookingId = StableId.fromString("22222222-2222-2222-2222-222222222222");
        Money over = Money.of(new BigDecimal("50.00"));
        Payment p = Payment.create(
                shopId, bookingId, null, null, null,
                amount, over, PaymentMethod.CARD, when, null);

        assertEquals(bookingId, p.getBookingId().orElseThrow());
        assertEquals(over, p.getOverpaymentAmount());
        assertFalse(p.affectsPhysicalCash());
    }
}
