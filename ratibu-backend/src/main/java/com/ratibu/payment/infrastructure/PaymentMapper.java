package com.ratibu.payment.infrastructure;

import com.ratibu.common.domain.Money;
import com.ratibu.common.domain.StableId;
import com.ratibu.payment.domain.Payment;
import com.ratibu.payment.domain.PaymentMethod;

final class PaymentMapper {

    private PaymentMapper() {
    }

    static PaymentJpaEntity toEntity(Payment payment) {
        return new PaymentJpaEntity(
                payment.getId().asUuid(),
                payment.getShopId().asUuid(),
                payment.getBookingId().map(StableId::asUuid).orElse(null),
                payment.getClientId().map(StableId::asUuid).orElse(null),
                payment.getWorkerId().map(StableId::asUuid).orElse(null),
                payment.getServiceId().map(StableId::asUuid).orElse(null),
                payment.getAmount().asBigDecimal(),
                payment.getOverpaymentAmount().asBigDecimal(),
                payment.getMethod().name(),
                payment.getReceivedAt(),
                payment.getNote().orElse(null),
                payment.getCreatedAt());
    }

    static Payment toDomain(PaymentJpaEntity entity) {
        return Payment.reconstitute(
                StableId.fromUuid(entity.getId()),
                StableId.fromUuid(entity.getShopId()),
                entity.getBookingId() != null ? StableId.fromUuid(entity.getBookingId()) : null,
                entity.getClientId() != null ? StableId.fromUuid(entity.getClientId()) : null,
                entity.getWorkerId() != null ? StableId.fromUuid(entity.getWorkerId()) : null,
                entity.getServiceId() != null ? StableId.fromUuid(entity.getServiceId()) : null,
                Money.of(entity.getAmount()),
                Money.of(entity.getOverpaymentAmount()),
                PaymentMethod.valueOf(entity.getMethod()),
                entity.getReceivedAt(),
                entity.getNote(),
                entity.getCreatedAt());
    }
}
