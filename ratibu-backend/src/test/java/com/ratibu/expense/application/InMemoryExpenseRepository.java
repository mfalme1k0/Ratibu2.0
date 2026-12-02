package com.ratibu.expense.application;

import com.ratibu.common.domain.StableId;
import com.ratibu.expense.domain.Expense;
import com.ratibu.expense.domain.ExpenseRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryExpenseRepository implements ExpenseRepository {

    private final Map<StableId, Expense> store = new ConcurrentHashMap<>();

    @Override
    public Expense save(Expense expense) {
        Expense snap = copy(expense);
        store.put(snap.getId(), snap);
        return snap;
    }

    @Override
    public Optional<Expense> findById(StableId id) {
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public List<Expense> findByShopId(StableId shopId) {
        return store.values().stream()
                .filter(e -> e.getShopId().equals(shopId))
                .map(this::copy)
                .toList();
    }

    @Override
    public boolean existsById(StableId id) {
        return store.containsKey(id);
    }

    private Expense copy(Expense e) {
        return Expense.reconstitute(
                e.getId(), e.getShopId(), e.getWorkerId().orElse(null),
                e.getAmount(), e.getCategory(), e.getMethod(),
                e.getIncurredAt(), e.getNote().orElse(null), e.getCreatedAt());
    }
}
