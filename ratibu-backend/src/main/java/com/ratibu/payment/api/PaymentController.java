package com.ratibu.payment.api;

import com.ratibu.payment.application.CreatePaymentCommand;
import com.ratibu.payment.application.CreatePaymentResult;
import com.ratibu.payment.application.CreatePaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

/**
 * Thin REST adapter for Payment (ADR-006, ADR-011, ADR-012 §10 / §18).
 */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final CreatePaymentService createPaymentService;

    public PaymentController(CreatePaymentService createPaymentService) {
        this.createPaymentService = createPaymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        CreatePaymentCommand command = new CreatePaymentCommand(
                Optional.ofNullable(request.paymentId()).filter(id -> !id.isBlank()),
                request.shopId(),
                Optional.ofNullable(request.bookingId()).filter(id -> !id.isBlank()),
                Optional.ofNullable(request.clientId()).filter(id -> !id.isBlank()),
                Optional.ofNullable(request.workerId()).filter(id -> !id.isBlank()),
                Optional.ofNullable(request.serviceId()).filter(id -> !id.isBlank()),
                request.amount(),
                request.method(),
                request.receivedAt(),
                Optional.ofNullable(request.note()).filter(n -> !n.isBlank()));

        CreatePaymentResult result = createPaymentService.execute(command);
        PaymentResponse body = PaymentResponse.from(result);
        HttpStatus status = result.alreadyExisted() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(body);
    }
}
