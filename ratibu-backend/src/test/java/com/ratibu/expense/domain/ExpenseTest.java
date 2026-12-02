package com.ratibu.expense.domain;

import com.ratibu.common.domain.DomainEvent;
import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExpenseTest {

    private final StableId shopId = StableId.fromString("11111111-1111-1111-1111-111111111111");
    private final Money amount = Money.of(new BigDecimal("2000.00"));
    private final Instant when = Instant.parse("2026-12-02T08:00:00Z");

    @Test
    void create_raisesExpenseCreated_cashAffectsPhysicalCash() {
        Expense e = Expense.create(
                StableId.generate(), shopId, null, amount,
                ExpenseCategory.SUPPLIES, ExpenseMethod.CASH, when, null, when);

        assertEquals(amount, e.getAmount());
        assertEquals(ExpenseCategory.SUPPLIES, e.getCategory());
        assertTrue(e.affectsPhysicalCash());

        List<DomainEvent> events = e.pullDomainEvents();
        assertEquals(1, events.size());
        assertInstanceOf(ExpenseCreated.class, events.getFirst());
    }

    @Test
    void card_doesNotAffectPhysicalCash() {
        Expense e = Expense.create(
                StableId.generate(), shopId, null, amount,
                ExpenseCategory.RENT, ExpenseMethod.CARD, when, "office rent", when);

        assertFalse(e.affectsPhysicalCash());
        assertEquals("office rent", e.getNote().orElseThrow());
    }

    @Test
    void create_rejectsZeroAmount() {
        assertThrows(InvariantViolationException.class, () -> Expense.create(
                StableId.generate(), shopId, null, Money.zero(),
                ExpenseCategory.OTHER, ExpenseMethod.CASH, when, null, when));
    }
}
