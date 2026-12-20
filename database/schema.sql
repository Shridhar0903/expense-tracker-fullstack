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