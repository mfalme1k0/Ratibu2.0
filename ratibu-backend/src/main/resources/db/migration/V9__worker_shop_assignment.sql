-- Worker → Shop assignment (ADR-004 §8, ADR-013 §8.6)
-- Separate aggregate: owns the (worker_id, shop_id) relationship
-- independently of Worker lifecycle. Cross-aggregate refs by plain UUID
-- columns, matching the booking table convention.

CREATE TABLE worker_shop_assignment (
    id           UUID                     PRIMARY KEY,
    worker_id    UUID                     NOT NULL,
    shop_id      UUID                     NOT NULL,
    assigned_at  TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_wsa_worker
        FOREIGN KEY (worker_id) REFERENCES worker (id) ON DELETE CASCADE,
    CONSTRAINT fk_wsa_shop
        FOREIGN KEY (shop_id) REFERENCES shop (id) ON DELETE CASCADE,
    CONSTRAINT uq_wsa_worker_shop UNIQUE (worker_id, shop_id)
);

CREATE INDEX idx_wsa_worker_id ON worker_shop_assignment (worker_id);
CREATE INDEX idx_wsa_shop_id   ON worker_shop_assignment (shop_id);
