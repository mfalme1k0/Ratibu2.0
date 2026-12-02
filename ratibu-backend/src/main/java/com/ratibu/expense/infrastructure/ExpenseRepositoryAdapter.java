package com.ratibu.expense.infrastructure;

import com.ratibu.common.domain.StableId;
import com.ratibu.expense.domain.Expense;
import com.ratibu.expense.domain.ExpenseRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class ExpenseRepositoryAdapter implements ExpenseRepository {

    private final SpringDataExpenseRepository springData;

    public ExpenseRepositoryAdapter(SpringDataExpenseRepository springData) {
        this.springData = springData;
    }

    @Override
    public Expense save(Expense expense) {
        Optional<ExpenseJpaEntity> existing = springData.findById(expense.getId().asUuid());
        ExpenseJpaEntity entity = existing.orElseGet(() -> ExpenseMapper.toEntity(expense));
        return ExpenseMapper.toDomain(springData.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Expense> findById(StableId id) {
        return springData.findById(id.asUuid()).map(ExpenseMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Expense> findByShopId(StableId shopId) {
        return springData.findByShopId(shopId.asUuid()).stream()
                .map(ExpenseMapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(StableId id) {
        return springData.existsById(id.asUuid());
    }
}
