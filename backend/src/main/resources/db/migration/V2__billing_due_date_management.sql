ALTER TABLE cards
    ADD COLUMN IF NOT EXISTS billing_cycle_day INTEGER,
    ADD COLUMN IF NOT EXISTS payment_due_day INTEGER,
    ADD COLUMN IF NOT EXISTS last_statement_date DATE,
    ADD COLUMN IF NOT EXISTS next_statement_date DATE,
    ADD COLUMN IF NOT EXISTS last_payment_date DATE,
    ADD COLUMN IF NOT EXISTS next_payment_due_date DATE,
    ADD COLUMN IF NOT EXISTS current_outstanding_balance NUMERIC(38, 2),
    ADD COLUMN IF NOT EXISTS minimum_amount_due NUMERIC(38, 2),
    ADD COLUMN IF NOT EXISTS interest_rate NUMERIC(38, 2),
    ADD COLUMN IF NOT EXISTS late_fee NUMERIC(38, 2);

UPDATE cards
SET billing_cycle_day = COALESCE(billing_cycle_day, 5),
    payment_due_day = COALESCE(payment_due_day, 25),
    current_outstanding_balance = COALESCE(current_outstanding_balance, current_balance, 0),
    minimum_amount_due = COALESCE(minimum_amount_due, 0),
    available_credit = COALESCE(available_credit, credit_limit - COALESCE(current_balance, 0), credit_limit),
    interest_rate = COALESCE(interest_rate, 3.50),
    late_fee = COALESCE(late_fee, 500.00);

CREATE TABLE IF NOT EXISTS card_statements (
    id BIGSERIAL PRIMARY KEY,
    card_id BIGINT NOT NULL,
    statement_start_date DATE NOT NULL,
    statement_end_date DATE NOT NULL,
    statement_date DATE NOT NULL,
    payment_due_date DATE NOT NULL,
    total_spent NUMERIC(38, 2) NOT NULL DEFAULT 0,
    minimum_due NUMERIC(38, 2) NOT NULL DEFAULT 0,
    outstanding_balance NUMERIC(38, 2) NOT NULL DEFAULT 0,
    interest_charged NUMERIC(38, 2) NOT NULL DEFAULT 0,
    late_fee_charged NUMERIC(38, 2) NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    CONSTRAINT fk_card_statements_card
        FOREIGN KEY (card_id) REFERENCES cards(id),
    CONSTRAINT uk_card_statement_cycle
        UNIQUE (card_id, statement_date)
);

CREATE INDEX IF NOT EXISTS idx_card_statements_user_due
    ON card_statements(card_id, payment_due_date, status);

CREATE TABLE IF NOT EXISTS billing_reminder_logs (
    id BIGSERIAL PRIMARY KEY,
    statement_id BIGINT NOT NULL,
    reminder_type VARCHAR(40) NOT NULL,
    sent_on DATE NOT NULL,
    CONSTRAINT fk_billing_reminder_statement
        FOREIGN KEY (statement_id) REFERENCES card_statements(id),
    CONSTRAINT uk_statement_reminder_type
        UNIQUE (statement_id, reminder_type)
);

ALTER TABLE notifications
    ADD COLUMN IF NOT EXISTS recommendation VARCHAR(500),
    ADD COLUMN IF NOT EXISTS days_remaining INTEGER,
    ADD COLUMN IF NOT EXISTS due_date DATE,
    ADD COLUMN IF NOT EXISTS outstanding_balance NUMERIC(38, 2);
