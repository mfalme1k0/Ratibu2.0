package com.ratibu.payment.application;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

public record CreatePaymentCommand(
        Optional<String> paymentId,
        String shopId,
        Optional<String> bookingId,
        Optional<String> clientId,
        Optional<String> workerId,
        Optional<String> serviceId,
        BigDecimal amount,
        String method,
        Instant receivedAt,
        Optional<String> note
) {
}
