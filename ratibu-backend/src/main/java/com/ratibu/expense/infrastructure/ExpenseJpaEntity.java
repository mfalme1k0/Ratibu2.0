package com.ratibu.expense.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "expense")
public class ExpenseJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "shop_id", nullable = false, updatable = false)
    private UUID shopId;

    @Column(name = "worker_id", updatable = false)
    private UUID workerId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2, updatable = false)
    private BigDecimal amount;

    @Column(name = "category", nullable = false, length = 32, updatable = false)
    private String category;

    @Column(name = "method", nullable = false, length = 16, updatable = false)
    private String method;

    @Column(name = "incurred_at", nullable = false, updatable = false)
    private Instant incurredAt;

    @Column(name = "note", length = 1000, updatable = false)
    private String note;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ExpenseJpaEntity() {
    }

    public ExpenseJpaEntity(
            UUID id,
            UUID shopId,
            UUID workerId,
            BigDecimal amount,
            String category,
            String method,
            Instant incurredAt,
            String note,
            Instant createdAt) {
        this.id = id;
        this.shopId = shopId;
        this.workerId = workerId;
        this.amount = amount;
        this.category = category;
        this.method = method;
        this.incurredAt = incurredAt;
        this.note = note;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public UUID getShopId() { return shopId; }
    public UUID getWorkerId() { return workerId; }
    public BigDecimal getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getMethod() { return method; }
    public Instant getIncurredAt() { return incurredAt; }
    public String getNote() { return note; }
    public Instant getCreatedAt() { return createdAt; }
}
