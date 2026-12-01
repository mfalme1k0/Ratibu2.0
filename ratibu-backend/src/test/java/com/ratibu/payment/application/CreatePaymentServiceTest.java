package com.ratibu.payment.application;

import com.ratibu.booking.application.InMemoryBookingRepository;
import com.ratibu.booking.domain.Booking;
import com.ratibu.business.domain.Business;
import com.ratibu.business.domain.BusinessName;
import com.ratibu.business.domain.CurrencyCode;
import com.ratibu.catalog.application.InMemoryCatalogServiceRepository;
import com.ratibu.catalog.domain.CatalogService;
import com.ratibu.catalog.domain.ServiceName;
import com.ratibu.client.application.InMemoryClientRepository;
import com.ratibu.client.domain.Client;
import com.ratibu.client.domain.ClientName;
import com.ratibu.common.domain.Money;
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

class CreatePaymentServiceTest {

    private InMemoryPaymentRepository paymentRepository;
    private TestShopRepository shopRepository;
    private InMemoryBookingRepository bookingRepository;
    private InMemoryClientRepository clientRepository;
    private InMemoryWorkerRepository workerRepository;
    private InMemoryCatalogServiceRepository catalogRepository;
    private CreatePaymentService service;

    private String shopId;
    private String bookingId;
    private final Instant receivedAt = Instant.parse("2026-12-01T10:17:00Z");

    @BeforeEach
    void setUp() {
        paymentRepository = new InMemoryPaymentRepository();
        shopRepository = new TestShopRepository();
        bookingRepository = new InMemoryBookingRepository();
        clientRepository = new InMemoryClientRepository();
        workerRepository = new InMemoryWorkerRepository();
        catalogRepository = new InMemoryCatalogServiceRepository();
        service = new CreatePaymentService(
                paymentRepository, shopRepository, bookingRepository,
                clientRepository, workerRepository, catalogRepository);

        Business business = Business.create(BusinessName.of("Biz"), CurrencyCode.of("KES"));
        Shop shop = Shop.create(business.getId(), ShopName.of("Westlands"));
        shopRepository.save(shop);
        shopId = shop.getId().toString();

        Client client = Client.create(business.getId(), ClientName.of("Jane"), null, null, null);
        clientRepository.save(client);

        CatalogService catalogService = CatalogService.create(
                business.getId(), ServiceName.of("Haircut"), null, Money.of(new BigDecimal("500")));
        catalogRepository.save(catalogService);

        Booking booking = Booking.create(
                shop.getId(), client.getId(), catalogService.getId(), null,
                Instant.parse("2026-12-01T10:00:00Z"), 30, Money.of(new BigDecimal("500.00")));
        bookingRepository.save(booking);
        bookingId = booking.getId().toString();
    }

    @Test
    void execute_recordsStandaloneCashPayment() {
        CreatePaymentResult result = service.execute(new CreatePaymentCommand(
                Optional.empty(), shopId, Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(),
                new BigDecimal("300.00"), "CASH", receivedAt, Optional.of("walk-in")));

        assertFalse(result.alreadyExisted());
        assertEquals(0, new BigDecimal("300.00").compareTo(result.amount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.overpaymentAmount()));
        assertEquals("CASH", result.method());
        assertTrue(result.affectsPhysicalCash());
        assertNull(result.bookingId());
        assertEquals("walk-in", result.note());
    }

    @Test
    void execute_linksPaymentToBooking_noOverpayment() {
        CreatePaymentResult result = service.execute(new CreatePaymentCommand(
                Optional.empty(), shopId, Optional.of(bookingId), Optional.empty(),
                Optional.empty(), Optional.empty(),
                new BigDecimal("500.00"), "MOBILE_MONEY", receivedAt, Optional.empty()));

        assertEquals(bookingId, result.bookingId());
        assertEquals("MOBILE_MONEY", result.method());
        assertFalse(result.affectsPhysicalCash());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.overpaymentAmount()));
    }

    @Test
    void execute_recordsOverpaymentAgainstBooking() {
        CreatePaymentResult result = service.execute(new CreatePaymentCommand(
                Optional.empty(), shopId, Optional.of(bookingId), Optional.empty(),
                Optional.empty(), Optional.empty(),
                new BigDecimal("600.00"), "CASH", receivedAt, Optional.empty()));

        assertEquals(0, new BigDecimal("100.00").compareTo(result.overpaymentAmount()));
    }

    @Test
    void execute_partialThenCompletingPayment_tracksOverpaymentOnSecond() {
        service.execute(new CreatePaymentCommand(
                Optional.empty(), shopId, Optional.of(bookingId), Optional.empty(),
                Optional.empty(), Optional.empty(),
                new BigDecimal("400.00"), "CASH", receivedAt, Optional.empty()));

        CreatePaymentResult second = service.execute(new CreatePaymentCommand(
                Optional.empty(), shopId, Optional.of(bookingId), Optional.empty(),
                Optional.empty(), Optional.empty(),
                new BigDecimal("200.00"), "CASH", receivedAt, Optional.empty()));

        assertEquals(0, new BigDecimal("100.00").compareTo(second.overpaymentAmount()));
    }

    @Test
    void execute_samePaymentId_isIdempotent() {
        String paymentId = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee";
        CreatePaymentCommand cmd = new CreatePaymentCommand(
                Optional.of(paymentId), shopId, Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(),
                new BigDecimal("250.00"), "CARD", receivedAt, Optional.empty());

        CreatePaymentResult first = service.execute(cmd);
        CreatePaymentResult second = service.execute(cmd);

        assertEquals(first.paymentId(), second.paymentId());
        assertTrue(second.alreadyExisted());
        assertEquals(1, paymentRepository.findByShopId(StableId.fromString(shopId)).size());
    }

    @Test
    void execute_rejectsUnknownShop() {
        assertThrows(NotFoundException.class, () -> service.execute(new CreatePaymentCommand(
                Optional.empty(), "99999999-9999-9999-9999-999999999999",
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                BigDecimal.TEN, "CASH", receivedAt, Optional.empty())));
    }

    @Test
    void execute_rejectsInvalidMethod() {
        assertThrows(InvariantViolationException.class, () -> service.execute(new CreatePaymentCommand(
                Optional.empty(), shopId, Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(),
                BigDecimal.TEN, "BITCOIN", receivedAt, Optional.empty())));
    }

    @Test
    void execute_rejectsBookingFromOtherShop() {
        Business otherBiz = Business.create(BusinessName.of("Other"), CurrencyCode.of("KES"));
        Shop otherShop = Shop.create(otherBiz.getId(), ShopName.of("Karen"));
        shopRepository.save(otherShop);

        assertThrows(InvariantViolationException.class, () -> service.execute(new CreatePaymentCommand(
                Optional.empty(), otherShop.getId().toString(), Optional.of(bookingId),
                Optional.empty(), Optional.empty(), Optional.empty(),
                new BigDecimal("100"), "CASH", receivedAt, Optional.empty())));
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
