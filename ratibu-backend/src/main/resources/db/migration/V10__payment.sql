-- Payment aggregate (ADR-006 §5, ADR-011 §5–§13, ADR-012 §10, ADR-013 §3)
-- Independent of Booking; optional FK references for attribution.
-- Amount is money actually received. overpayment_amount records excess vs amount due
-- when linked to a booking; never becomes silent client credit.

CREATE TABLE payment (
    id                   UUID                        PRIMARY KEY,
    shop_id              UUID                        NOT NULL,
    booking_id           UUID,
    client_id            UUID,
    worker_id            UUID,
    service_id           UUID,
    amount               NUMERIC(19, 2)              NOT NULL,
    overpayment_amount   NUMERIC(19, 2)              NOT NULL DEFAULT 0,
    method               VARCHAR(16)                 NOT NULL,
    received_at          TIMESTAMP WITH TIME ZONE    NOT NULL,
    note                 VARCHAR(1000),
    created_at           TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT fk_payment_shop
        FOREIGN KEY (shop_id) REFERENCES shop (id) ON DELETE CASCADE,
    CONSTRAINT fk_payment_booking
        FOREIGN KEY (booking_id) REFERENCES booking (id) ON DELETE SET NULL,
    CONSTRAINT fk_payment_client
        FOREIGN KEY (client_id) REFERENCES client (id) ON DELETE SET NULL,
    CONSTRAINT fk_payment_worker
        FOREIGN KEY (worker_id) REFERENCES worker (id) ON DELETE SET NULL,
    CONSTRAINT fk_payment_service
        FOREIGN KEY (service_id) REFERENCES catalog_service (id) ON DELETE SET NULL,
    CONSTRAINT chk_payment_amount_positive
        CHECK (amount > 0),
    CONSTRAINT chk_payment_overpayment_non_negative
        CHECK (overpayment_amount >= 0),
    CONSTRAINT chk_payment_overpayment_lte_amount
        CHECK (overpayment_amount <= amount),
    CONSTRAINT chk_payment_method
        CHECK (method IN ('CASH', 'MOBILE_MONEY', 'CARD'))
);

CREATE INDEX idx_payment_shop_id ON payment (shop_id);
CREATE INDEX idx_payment_booking_id ON payment (booking_id);
CREATE INDEX idx_payment_client_id ON payment (client_id);
CREATE INDEX idx_payment_received_at ON payment (received_at);
CREATE INDEX idx_payment_method ON payment (method);
