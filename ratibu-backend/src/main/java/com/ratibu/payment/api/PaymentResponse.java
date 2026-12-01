package com.ratibu.payment.api;

import com.ratibu.payment.application.CreatePaymentResult;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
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
    public static PaymentResponse from(CreatePaymentResult result) {
        return new PaymentResponse(
                result.paymentId(),
                result.shopId(),
                result.bookingId(),
                result.clientId(),
                result.workerId(),
                result.serviceId(),
                result.amount(),
                result.overpaymentAmount(),
                result.method(),
                result.affectsPhysicalCash(),
                result.receivedAt(),
                result.note(),
                result.createdAt(),
                result.alreadyExisted());
    }
}
