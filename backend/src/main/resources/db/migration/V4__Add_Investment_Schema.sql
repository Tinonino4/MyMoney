CREATE TABLE investments (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    platform VARCHAR(100),
    type VARCHAR(50),
    invested_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    current_value DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(10) DEFAULT 'EUR',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_investments_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_investments_user_id ON investments(user_id);
