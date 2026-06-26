-- V1__Initial_Schema.sql
-- Usamos gen_random_uuid() nativo de PostgreSQL 13+

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    base_currency VARCHAR(3) DEFAULT 'EUR',
    timezone VARCHAR(50) DEFAULT 'Europe/Madrid',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL, -- checking, savings, investment
    currency VARCHAR(3) NOT NULL,
    balance DECIMAL(15,4) DEFAULT 0.0000,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_accounts_user ON accounts(user_id);

CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id) ON DELETE CASCADE, -- NULL significa global
    parent_id UUID REFERENCES categories(id) ON DELETE SET NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL, -- income, expense, transfer
    color_hex VARCHAR(7),
    icon VARCHAR(50)
);

CREATE INDEX idx_categories_user ON categories(user_id);

CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    account_id UUID NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    category_id UUID REFERENCES categories(id) ON DELETE SET NULL,
    date TIMESTAMP NOT NULL,
    amount DECIMAL(15,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    description TEXT,
    notes TEXT,
    original_hash VARCHAR(64) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índices Claves para Dashboards e Informes
CREATE INDEX idx_tx_user_date ON transactions(user_id, date DESC);
CREATE INDEX idx_tx_account_date ON transactions(account_id, date DESC);

-- Búsqueda por texto 
ALTER TABLE transactions 
ADD COLUMN textsearchable_index_col tsvector 
GENERATED ALWAYS AS (to_tsvector('spanish', coalesce(description, '') || ' ' || coalesce(notes, ''))) STORED;

CREATE INDEX textsearch_idx ON transactions USING GIN(textsearchable_index_col);
