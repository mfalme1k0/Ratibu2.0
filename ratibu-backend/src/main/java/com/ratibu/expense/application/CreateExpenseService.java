package com.ratibu.expense.application;

import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import com.ratibu.common.exception.NotFoundException;
import com.ratibu.expense.domain.Expense;
import com.ratibu.expense.domain.ExpenseCategory;
import com.ratibu.expense.domain.ExpenseMethod;
import com.ratibu.expense.domain.ExpenseRepository;
import com.ratibu.shop.domain.Shop;
import com.ratibu.shop.domain.ShopRepository;
import com.ratibu.worker.domain.Worker;
import com.ratibu.worker.domain.WorkerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

/**
 * Records business spending (ADR-011 §21–§22). Cash expenses affect physical cash;
 * Cash Book is not updated here.
 */
@Service
public class CreateExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ShopRepository shopRepository;
    private final WorkerRepository workerRepository;

    public CreateExpenseService(
            ExpenseRepository expenseRepository,
            ShopRepository shopRepository,
            WorkerRepository workerRepository) {
        this.expenseRepository = expenseRepository;
        this.shopRepository = shopRepository;
        this.workerRepository = workerRepository;
    }

    @Transactional
    public CreateExpenseResult execute(CreateExpenseCommand command) {
        if (command.amount() == null) {
            throw new InvariantViolationException("amount is required");
        }
        if (command.category() == null || command.category().isBlank()) {
            throw new InvariantViolationException("category is required");
        }
        if (command.method() == null || command.method().isBlank()) {
            throw new InvariantViolationException("method is required");
        }
        if (command.incurredAt() == null) {
            throw new InvariantViolationException("incurredAt is required");
        }

        StableId shopId = StableId.fromString(command.shopId());
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new NotFoundException("Shop not found: " + command.shopId()));
        if (!shop.isActive()) {
            throw new InvariantViolationException("Cannot record expense at a closed shop");
        }

        ExpenseCategory category = parseCategory(command.category());
        ExpenseMethod method = parseMethod(command.method());
        Money amount = Money.of(command.amount());

        Optional<StableId> clientExpenseId = command.expenseId().map(StableId::fromString);
        if (clientExpenseId.isPresent()) {
            Optional<Expense> existing = expenseRepository.findById(clientExpenseId.get());
            if (existing.isPresent()) {
                return toResult(existing.get(), true);
            }
        }

        StableId workerId = null;
        if (command.workerId().isPresent() && !command.workerId().get().isBlank()) {
            workerId = StableId.fromString(command.workerId().get());
            Worker worker = workerRepository.findById(workerId)
                    .orElseThrow(() -> new NotFoundException(
                            "Worker not found: " + command.workerId().get()));
            if (!worker.getBusinessId().equals(shop.getBusinessId())) {
                throw new InvariantViolationException("Worker does not belong to the shop's business");
            }
        }

        Instant createdAt = Instant.now();
        StableId expenseId = clientExpenseId.orElseGet(StableId::generate);
        String note = command.note().orElse(null);

        Expense expense = Expense.create(
                expenseId, shopId, workerId, amount, category, method,
                command.incurredAt(), note, createdAt);

        Expense saved = expenseRepository.save(expense);
        return toResult(saved, false);
    }

    private static ExpenseCategory parseCategory(String raw) {
        try {
            return ExpenseCategory.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvariantViolationException(
                    "category must be one of: SUPPLIES, RENT, UTILITIES, TRANSPORT, "
                            + "SALARIES, MAINTENANCE, MARKETING, OTHER");
        }
    }

    private static ExpenseMethod parseMethod(String raw) {
        try {
            return ExpenseMethod.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new InvariantViolationException(
                    "method must be one of: CASH, MOBILE_MONEY, CARD");
        }
    }

    private static CreateExpenseResult toResult(Expense expense, boolean alreadyExisted) {
        return new CreateExpenseResult(
                expense.getId().toString(),
                expense.getShopId().toString(),
                expense.getWorkerId().map(Object::toString).orElse(null),
                expense.getAmount().asBigDecimal(),
                expense.getCategory().name(),
                expense.getMethod().name(),
                expense.affectsPhysicalCash(),
                expense.getIncurredAt(),
                expense.getNote().orElse(null),
                expense.getCreatedAt(),
                alreadyExisted);
    }
}
