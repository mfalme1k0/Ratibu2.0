package com.ratibu.expense.infrastructure;

import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.expense.domain.Expense;
import com.ratibu.expense.domain.ExpenseCategory;
import com.ratibu.expense.domain.ExpenseMethod;

final class ExpenseMapper {

    private ExpenseMapper() {
    }

    static ExpenseJpaEntity toEntity(Expense expense) {
        return new ExpenseJpaEntity(
                expense.getId().asUuid(),
                expense.getShopId().asUuid(),
                expense.getWorkerId().map(StableId::asUuid).orElse(null),
                expense.getAmount().asBigDecimal(),
                expense.getCategory().name(),
                expense.getMethod().name(),
                expense.getIncurredAt(),
                expense.getNote().orElse(null),
                expense.getCreatedAt());
    }

    static Expense toDomain(ExpenseJpaEntity entity) {
        return Expense.reconstitute(
                StableId.fromUuid(entity.getId()),
                StableId.fromUuid(entity.getShopId()),
                entity.getWorkerId() != null ? StableId.fromUuid(entity.getWorkerId()) : null,
                Money.of(entity.getAmount()),
                ExpenseCategory.valueOf(entity.getCategory()),
                ExpenseMethod.valueOf(entity.getMethod()),
                entity.getIncurredAt(),
                entity.getNote(),
                entity.getCreatedAt());
    }
}
