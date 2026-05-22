CREATE TABLE sellers
(
    id                BIGSERIAL PRIMARY KEY,
    name              VARCHAR(255) NOT NULL,
    contact_info      VARCHAR(255) NOT NULL,
    registration_date TIMESTAMP    NOT NULL DEFAULT NOW(),
    deleted_at        TIMESTAMP
);

CREATE TABLE transactions
(
    id               BIGSERIAL PRIMARY KEY,
    seller_id        BIGINT         NOT NULL,
    amount           NUMERIC(10, 2) NOT NULL CHECK (amount > 0),
    payment_type     VARCHAR(255)   NOT NULL CHECK (payment_type IN ('CASH', 'CARD', 'TRANSFER')),
    transaction_date TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_transaction_seller
        FOREIGN KEY (seller_id)
            REFERENCES sellers (id)
);

CREATE INDEX idx_transactions_seller_id ON transactions (seller_id);
