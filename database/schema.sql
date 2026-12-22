-- Create the database if it does not already exist
CREATE DATABASE IF NOT EXISTS expense_tracker;

-- Switch context to the expense_tracker database
USE expense_tracker;

-- Store registered application users
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,               -- Unique user identifier
    name VARCHAR(100) NOT NULL,                      -- User full name
    email VARCHAR(150) NOT NULL UNIQUE,              -- Unique email for login/identification
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP   -- Record creation timestamp
);

-- Store individual expense transactions
CREATE TABLE expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,               -- Unique expense identifier
    user_id INT NOT NULL,                            -- References the owning user
    title VARCHAR(150) NOT NULL,                     -- Short label for the expense
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0), -- Positive monetary value with 2 decimals
    category VARCHAR(50) NOT NULL,                   -- Expense category (e.g., Food, Travel, Bills)
    expense_date DATE NOT NULL,                      -- Date when the expense occurred
    notes VARCHAR(255),                              -- Optional extra details
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,  -- Record creation timestamp
    CONSTRAINT fk_expenses_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE                            -- Remove expenses if the user is deleted
);

-- Seed one demo user for initial MVP testing (gets id = 1)
INSERT INTO users (name, email)
VALUES ('Rahul Patil', 'rahul@example.com');

-- Seed 5 sample expense rows for CRUD and analytics verification
INSERT INTO expenses (user_id, title, amount, category, expense_date, notes) VALUES
(1, 'D-Mart Grocery', 1250.50, 'Food', '2026-12-02', 'Monthly ration and vegetables'),
(1, 'Metro & Auto', 320.00, 'Travel', '2026-12-05', 'Office commute'),
(1, 'Electricity Bill', 980.00, 'Bills', '2026-12-08', 'MSEDCL December bill'),
(1, 'Lunch with Friends', 650.00, 'Food', '2026-12-12', 'Weekend lunch'),
(1, 'Mobile Recharge', 299.00, 'Bills', '2026-12-15', 'Monthly prepaid plan');




-- Switch to the expense_tracker database
USE expense_tracker;

-- Store separate balances per payment mode (CASH, GPAY) for each user
CREATE TABLE IF NOT EXISTS wallets (
    id INT AUTO_INCREMENT PRIMARY KEY,                         -- Unique wallet identifier
    user_id INT NOT NULL,                                      -- References owning user
    mode ENUM('CASH', 'GPAY') NOT NULL,                       -- Payment mode wallet
    balance DECIMAL(12, 2) NOT NULL DEFAULT 0.00
        CHECK (balance >= 0),                                  -- Prevent negative wallet balance
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,                           -- Last balance update timestamp
    UNIQUE KEY uq_user_wallet_mode (user_id, mode),            -- One CASH and one GPAY wallet per user
    CONSTRAINT fk_wallets_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- Add payment_mode to expenses so each expense deducts from the matching wallet
ALTER TABLE expenses
    ADD COLUMN payment_mode ENUM('CASH', 'GPAY') NOT NULL DEFAULT 'GPAY' AFTER category;

-- Record top-ups, expense deductions, and refunds for auditability
CREATE TABLE IF NOT EXISTS wallet_transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,                         -- Unique transaction identifier
    user_id INT NOT NULL,                                      -- References owning user
    mode ENUM('CASH', 'GPAY') NOT NULL,                       -- Affected wallet mode
    txn_type ENUM('TOPUP', 'EXPENSE', 'REFUND') NOT NULL,      -- Transaction direction
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),         -- Positive transaction amount
    reference_note VARCHAR(255),                               -- Optional description
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,            -- Transaction timestamp
    CONSTRAINT fk_txn_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- Seed initial CASH and GPAY wallets for demo user (id = 1)
INSERT INTO wallets (user_id, mode, balance) VALUES
(1, 'CASH', 2000.00),
(1, 'GPAY', 5000.00)
ON DUPLICATE KEY UPDATE balance = VALUES(balance);

-- Align sample expenses with a payment_mode
UPDATE expenses SET payment_mode = 'GPAY' WHERE id IN (1, 3, 5);
UPDATE expenses SET payment_mode = 'CASH' WHERE id IN (2, 4);