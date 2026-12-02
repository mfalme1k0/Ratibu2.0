-- Expense aggregate (ADR-011 §21–§22, ADR-012 §12)
-- Business spending, distinct from client payments.
-- Cash method => physical cash out (Cash Book reacts; not owned here).

CREATE TABLE expense (
    id                   UUID                        PRIMARY KEY,
    shop_id              UUID                        NOT NULL,
    worker_id            UUID,
    amount               NUMERIC(19, 2)              NOT NULL,
    category             VARCHAR(32)                 NOT NULL,
    method               VARCHAR(16)                 NOT NULL,
    incurred_at          TIMESTAMP WITH TIME ZONE    NOT NULL,
    note                 VARCHAR(1000),
    created_at           TIMESTAMP WITH TIME ZONE    NOT NULL,
    CONSTRAINT fk_expense_shop
        FOREIGN KEY (shop_id) REFERENCES shop (id) ON DELETE CASCADE,
    CONSTRAINT fk_expense_worker
        FOREIGN KEY (worker_id) REFERENCES worker (id) ON DELETE SET NULL,
    CONSTRAINT chk_expense_amount_positive
        CHECK (amount > 0),
    CONSTRAINT chk_expense_category
        CHECK (category IN (
            'SUPPLIES', 'RENT', 'UTILITIES', 'TRANSPORT',
            'SALARIES', 'MAINTENANCE', 'MARKETING', 'OTHER')),
    CONSTRAINT chk_expense_method
        CHECK (method IN ('CASH', 'MOBILE_MONEY', 'CARD'))
);

CREATE INDEX idx_expense_shop_id ON expense (shop_id);
CREATE INDEX idx_expense_category ON expense (category);
CREATE INDEX idx_expense_incurred_at ON expense (incurred_at);
CREATE INDEX idx_expense_method ON expense (method);
