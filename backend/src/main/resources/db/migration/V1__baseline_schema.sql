CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    password VARCHAR(255),
    role VARCHAR(30) NOT NULL,
    created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cards (
    id BIGSERIAL PRIMARY KEY,
    card_number VARCHAR(255) NOT NULL UNIQUE,
    holder_name VARCHAR(255) NOT NULL,
    expiry_date VARCHAR(255) NOT NULL,
    cvv VARCHAR(255) NOT NULL,
    issue_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP,
    user_id BIGINT NOT NULL,
    credit_limit NUMERIC(38, 2),
    available_credit NUMERIC(38, 2),
    current_balance NUMERIC(38, 2),
    card_type VARCHAR(30),
    CONSTRAINT fk_cards_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    card_id BIGINT NOT NULL,
    amount NUMERIC(38, 2) NOT NULL,
    merchant_name VARCHAR(255) NOT NULL,
    country VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    transaction_time TIMESTAMP,
    fraud_reason VARCHAR(255),
    CONSTRAINT fk_transactions_card
        FOREIGN KEY (card_id) REFERENCES cards(id)
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    amount NUMERIC(38, 2),
    payment_time TIMESTAMP,
    card_id BIGINT,
    CONSTRAINT fk_payments_card
        FOREIGN KEY (card_id) REFERENCES cards(id)
);

CREATE TABLE IF NOT EXISTS fraud_alerts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    card_id BIGINT,
    transaction_id BIGINT,
    fraud_reason VARCHAR(255),
    risk_score INTEGER,
    review_status VARCHAR(255),
    created_at TIMESTAMP,
    ai_risk_level VARCHAR(255),
    ai_explanation VARCHAR(5000),
    ai_recommendation VARCHAR(1000),
    ai_confidence INTEGER,
    ai_model VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    type VARCHAR(30) NOT NULL,
    is_read BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_notifications_user
        FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX IF NOT EXISTS idx_cards_user ON cards(user_id);
CREATE INDEX IF NOT EXISTS idx_transactions_card ON transactions(card_id);
CREATE INDEX IF NOT EXISTS idx_payments_card ON payments(card_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(user_id);
