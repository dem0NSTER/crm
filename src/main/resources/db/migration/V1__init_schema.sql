CREATE TABLE sellers
(
    id                BIGSERIAL PRIMARY KEY,
    name              VARCHAR(255),
    contact_info      VARCHAR(255),
    registration_date TIMESTAMP
);

CREATE TABLE transactions
(
    id               BIGSERIAL PRIMARY KEY,
    seller_id        BIGINT         NOT NULL,
    amount           NUMERIC(19, 2),
    payment_type     VARCHAR(255),
    transaction_date TIMESTAMP,

    CONSTRAINT fk_transaction_seller
        FOREIGN KEY (seller_id)
            REFERENCES sellers (id)
);

CREATE INDEX idx_transactions_seller_id ON transactions (seller_id);
