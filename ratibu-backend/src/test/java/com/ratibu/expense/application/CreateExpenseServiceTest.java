package com.ratibu.expense.application;

import com.ratibu.business.domain.Business;
import com.ratibu.business.domain.BusinessName;
import com.ratibu.business.domain.CurrencyCode;
import com.ratibu.common.domain.StableId;
import com.ratibu.common.exception.InvariantViolationException;
import com.ratibu.common.exception.NotFoundException;
import com.ratibu.shop.domain.Shop;
import com.ratibu.shop.domain.ShopName;
import com.ratibu.shop.domain.ShopRepository;
import com.ratibu.worker.application.InMemoryWorkerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

class CreateExpenseServiceTest {

    private InMemoryExpenseRepository expenseRepository;
    private TestShopRepository shopRepository;
    private InMemoryWorkerRepository workerRepository;
    private CreateExpenseService service;
    private String shopId;
    private final Instant incurredAt = Instant.parse("2026-12-02T09:00:00Z");

    @BeforeEach
    void setUp() {
        expenseRepository = new InMemoryExpenseRepository();
        shopRepository = new TestShopRepository();
        workerRepository = new InMemoryWorkerRepository();
        service = new CreateExpenseService(expenseRepository, shopRepository, workerRepository);

        Business business = Business.create(BusinessName.of("Biz"), CurrencyCode.of("KES"));
        Shop shop = Shop.create(business.getId(), ShopName.of("Westlands"));
        shopRepository.save(shop);
        shopId = shop.getId().toString();
    }

    @Test
    void execute_recordsCashExpense() {
        CreateExpenseResult result = service.execute(new CreateExpenseCommand(
                Optional.empty(), shopId, Optional.empty(),
                new BigDecimal("2000.00"), "SUPPLIES", "CASH", incurredAt, Optional.of("shampoo")));

        assertFalse(result.alreadyExisted());
        assertEquals(0, new BigDecimal("2000.00").compareTo(result.amount()));
        assertEquals("SUPPLIES", result.category());
        assertEquals("CASH", result.method());
        assertTrue(result.affectsPhysicalCash());
        assertEquals("shampoo", result.note());
    }

    @Test
    void execute_sameExpenseId_isIdempotent() {
        String expenseId = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee";
        CreateExpenseCommand cmd = new CreateExpenseCommand(
                Optional.of(expenseId), shopId, Optional.empty(),
                new BigDecimal("500.00"), "UTILITIES", "MOBILE_MONEY", incurredAt, Optional.empty());

        CreateExpenseResult first = service.execute(cmd);
        CreateExpenseResult second = service.execute(cmd);

        assertEquals(first.expenseId(), second.expenseId());
        assertTrue(second.alreadyExisted());
        assertEquals(1, expenseRepository.findByShopId(StableId.fromString(shopId)).size());
    }

    @Test
    void execute_rejectsUnknownShop() {
        assertThrows(NotFoundException.class, () -> service.execute(new CreateExpenseCommand(
                Optional.empty(), "99999999-9999-9999-9999-999999999999", Optional.empty(),
                BigDecimal.TEN, "OTHER", "CASH", incurredAt, Optional.empty())));
    }

    @Test
    void execute_rejectsInvalidCategory() {
        assertThrows(InvariantViolationException.class, () -> service.execute(new CreateExpenseCommand(
                Optional.empty(), shopId, Optional.empty(),
                BigDecimal.TEN, "SNACKS", "CASH", incurredAt, Optional.empty())));
    }

    static final class TestShopRepository implements ShopRepository {
        private final Map<StableId, Shop> store = new ConcurrentHashMap<>();

        @Override
        public Shop save(Shop shop) {
            store.put(shop.getId(), shop);
            return shop;
        }

        @Override
        public Optional<Shop> findById(StableId id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public boolean existsById(StableId id) {
            return store.containsKey(id);
        }

        @Override
        public List<Shop> findByBusinessId(StableId businessId) {
            return store.values().stream().filter(s -> s.getBusinessId().equals(businessId)).toList();
        }
    }
}
