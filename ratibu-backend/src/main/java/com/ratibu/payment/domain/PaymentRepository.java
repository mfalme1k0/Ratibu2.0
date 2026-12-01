package com.ratibu.payment.domain;

import com.ratibu.common.domain.StableId;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(StableId id);

    List<Payment> findByShopId(StableId shopId);

    List<Payment> findByBookingId(StableId bookingId);

    boolean existsById(StableId id);
}
