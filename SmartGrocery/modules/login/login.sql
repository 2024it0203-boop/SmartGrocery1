-- PostgreSQL Schema for Login Module (Users & Authentication)
-- SmartGrocery Family Shop Management System

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    pin_code VARCHAR(10) UNIQUE NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(50) DEFAULT 'family',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Index on pin_code for instant lookup
CREATE INDEX IF NOT EXISTS idx_users_pin_code ON users(pin_code);

-- Seed Initial Five Family Users
-- 5577 = Ganesakumar
-- 1109 = Jothi
-- 0806 = Abinaya
-- 2227 = Sandhiya
-- 2411 = Kavipriyan

INSERT INTO users (pin_code, pin_hash, name, role)
VALUES 
    ('5577', 'pbkdf2:sha256:600000$5577$seed5577hash', 'Ganesakumar', 'admin'),
    ('1109', 'pbkdf2:sha256:600000$1109$seed1109hash', 'Jothi', 'family'),
    ('0806', 'pbkdf2:sha256:600000$0806$seed0806hash', 'Abinaya', 'family'),
    ('2227', 'pbkdf2:sha256:600000$2227$seed2227hash', 'Sandhiya', 'family'),
    ('2411', 'pbkdf2:sha256:600000$2411$seed2411hash', 'Kavipriyan', 'family')
ON CONFLICT (pin_code) DO UPDATE 
SET name = EXCLUDED.name,
    role = EXCLUDED.role;
