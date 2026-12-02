package com.ratibu.expense.domain;

import com.ratibu.common.domain.StableId;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository {

    Expense save(Expense expense);

    Optional<Expense> findById(StableId id);

    List<Expense> findByShopId(StableId shopId);

    boolean existsById(StableId id);
}
