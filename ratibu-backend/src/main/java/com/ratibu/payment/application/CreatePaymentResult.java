package com.ratibu.payment.application;

import java.math.BigDecimal;
import java.time.Instant;

public record CreatePaymentResult(
        String paymentId,
        String shopId,
        String bookingId,
        String clientId,
        String workerId,
        String serviceId,
        BigDecimal amount,
        BigDecimal overpaymentAmount,
        String method,
        boolean affectsPhysicalCash,
        Instant receivedAt,
        String note,
        Instant createdAt,
        boolean alreadyExisted
) {
}
