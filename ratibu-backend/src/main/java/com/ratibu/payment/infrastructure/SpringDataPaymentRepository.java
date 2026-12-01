package com.ratibu.payment.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface SpringDataPaymentRepository extends JpaRepository<PaymentJpaEntity, UUID> {

    List<PaymentJpaEntity> findByShopId(UUID shopId);

    List<PaymentJpaEntity> findByBookingId(UUID bookingId);
}
