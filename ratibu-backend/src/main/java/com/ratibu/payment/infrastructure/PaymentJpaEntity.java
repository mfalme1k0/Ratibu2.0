package com.ratibu.payment.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payment")
public class PaymentJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "shop_id", nullable = false, updatable = false)
    private UUID shopId;

    @Column(name = "booking_id", updatable = false)
    private UUID bookingId;

    @Column(name = "client_id", updatable = false)
    private UUID clientId;

    @Column(name = "worker_id", updatable = false)
    private UUID workerId;

    @Column(name = "service_id", updatable = false)
    private UUID serviceId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(name = "overpayment_amount", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal overpaymentAmount;

    @Column(name = "method", nullable = false, length = 16, updatable = false)
    private String method;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    @Column(name = "note", length = 1000, updatable = false)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected PaymentJpaEntity() {
    }

    public PaymentJpaEntity(
            UUID id,
            UUID shopId,
            UUID bookingId,
            UUID clientId,
            UUID workerId,
            UUID serviceId,
            BigDecimal amount,
            BigDecimal overpaymentAmount,
            String method,
            Instant receivedAt,
            String note,
            Instant createdAt) {
        this.id = id;
        this.shopId = shopId;
        this.bookingId = bookingId;
        this.clientId = clientId;
        this.workerId = workerId;
        this.serviceId = serviceId;
        this.amount = amount;
        this.overpaymentAmount = overpaymentAmount;
        this.method = method;
        this.receivedAt = receivedAt;
        this.note = note;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getShopId() { return shopId; }
    public UUID getBookingId() { return bookingId; }
    public UUID getClientId() { return clientId; }
    public UUID getWorkerId() { return workerId; }
    public UUID getServiceId() { return serviceId; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getOverpaymentAmount() { return overpaymentAmount; }
    public String getMethod() { return method; }
    public Instant getReceivedAt() { return receivedAt; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
