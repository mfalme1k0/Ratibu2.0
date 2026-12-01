package com.ratibu.payment.application;

import com.ratibu.common.domain.StableId;
import com.ratibu.payment.domain.Payment;
import com.ratibu.payment.domain.PaymentRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryPaymentRepository implements PaymentRepository {

    private final Map<StableId, Payment> store = new ConcurrentHashMap<>();

    @Override
    public Payment save(Payment payment) {
        Payment snap = copy(payment);
        store.put(snap.getId(), snap);
        return snap;
    }

    @Override
    public Optional<Payment> findById(StableId id) {
        return Optional.ofNullable(store.get(id)).map(this::copy);
    }

    @Override
    public List<Payment> findByShopId(StableId shopId) {
        return store.values().stream()
                .filter(p -> p.getShopId().equals(shopId))
                .map(this::copy)
                .toList();
    }

    @Override
    public List<Payment> findByBookingId(StableId bookingId) {
        return store.values().stream()
                .filter(p -> p.getBookingId().map(bookingId::equals).orElse(false))
                .map(this::copy)
                .toList();
    }

    @Override
    public boolean existsById(StableId id) {
        return store.containsKey(id);
    }

    private Payment copy(Payment p) {
        return Payment.reconstitute(
                p.getId(), p.getShopId(),
                p.getBookingId().orElse(null),
                p.getClientId().orElse(null),
                p.getWorkerId().orElse(null),
                p.getServiceId().orElse(null),
                p.getAmount(), p.getOverpaymentAmount(), p.getMethod(),
                p.getReceivedAt(), p.getNote().orElse(null), p.getCreatedAt());
    }
}
