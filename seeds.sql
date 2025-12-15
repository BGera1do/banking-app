-- =============================================
-- BANKING APPLICATION - DATABASE SEED SCRIPT
-- =============================================
-- 
-- This script creates databases, tables, and seeds all three with test data.
--
-- HOW TO RUN:
-- mysql -u root -proot -h localhost < seeds.sql
--
-- =============================================

-- =============================================
-- CREATE DATABASES
-- =============================================
CREATE DATABASE IF NOT EXISTS banking_auth;
CREATE DATABASE IF NOT EXISTS banking_users;
CREATE DATABASE IF NOT EXISTS banking_transactions;

-- =============================================
-- 1. BANKING_AUTH DATABASE - User Credentials
-- =============================================
USE banking_auth;

-- Create tables
CREATE TABLE IF NOT EXISTS user_credentials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(50) NOT NULL,
    user_id BIGINT,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    last_login DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    expiry_date DATETIME NOT NULL,
    user_credential_id BIGINT NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (user_credential_id) REFERENCES user_credentials(id) ON DELETE CASCADE
);

-- Clear existing seed data (optional - uncomment if needed)
-- DELETE FROM refresh_tokens;
-- DELETE FROM user_credentials WHERE username IN ('admin', 'banker1', 'banker2', 'client1', 'client2', 'client3');

-- Insert user credentials (passwords are BCrypt hashed)
-- All passwords: admin123, banker123, client123
INSERT INTO user_credentials (username, password, email, role, user_id, enabled, account_non_locked, created_at, updated_at)
VALUES 
    -- Admin
    ('admin', '$2b$10$X60Q3pEyoHFDeDXOT8P1OeSLIQgjfn1OTaThIHpa2u0Cv4ol.lWxC', 'admin@bank.com', 'ADMIN', 1, true, true, NOW(), NOW()),
    
    -- Bankers (managed by admin)
    ('banker1', '$2b$10$tse5pQlQF2.WvEtOiuwfKu4qRl0xGoVy0fo8LR1Vaenj4g7DIBdvS', 'john.banker@bank.com', 'BANKER', 2, true, true, NOW(), NOW()),
    ('banker2', '$2b$10$tse5pQlQF2.WvEtOiuwfKu4qRl0xGoVy0fo8LR1Vaenj4g7DIBdvS', 'sarah.williams@bank.com', 'BANKER', 3, true, true, NOW(), NOW()),
    ('banker3', '$2b$10$tse5pQlQF2.WvEtOiuwfKu4qRl0xGoVy0fo8LR1Vaenj4g7DIBdvS', 'michael.chen@bank.com', 'BANKER', 4, true, true, NOW(), NOW()),
    ('banker4', '$2b$10$tse5pQlQF2.WvEtOiuwfKu4qRl0xGoVy0fo8LR1Vaenj4g7DIBdvS', 'emma.davis@bank.com', 'BANKER', 5, true, true, NOW(), NOW()),
    
    -- Clients (managed by different bankers)
    -- Banker 1 (John) - 5 clients
    ('client1', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'alice.johnson@email.com', 'CLIENT', 6, true, true, NOW(), NOW()),
    ('client2', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'bob.smith@email.com', 'CLIENT', 7, true, true, NOW(), NOW()),
    ('client3', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'carol.white@email.com', 'CLIENT', 8, true, true, NOW(), NOW()),
    ('client4', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'david.miller@email.com', 'CLIENT', 9, true, true, NOW(), NOW()),
    ('client5', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'eve.brown@email.com', 'CLIENT', 10, true, true, NOW(), NOW()),
    
    -- Banker 2 (Sarah) - 4 clients
    ('client6', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'frank.taylor@email.com', 'CLIENT', 11, true, true, NOW(), NOW()),
    ('client7', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'grace.anderson@email.com', 'CLIENT', 12, true, true, NOW(), NOW()),
    ('client8', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'henry.thomas@email.com', 'CLIENT', 13, true, true, NOW(), NOW()),
    ('client9', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'ivy.martinez@email.com', 'CLIENT', 14, true, true, NOW(), NOW()),
    
    -- Banker 3 (Michael) - 3 clients
    ('client10', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'jack.wilson@email.com', 'CLIENT', 15, true, true, NOW(), NOW()),
    ('client11', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'kate.garcia@email.com', 'CLIENT', 16, true, true, NOW(), NOW()),
    ('client12', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'liam.rodriguez@email.com', 'CLIENT', 17, true, true, NOW(), NOW()),
    
    -- Banker 4 (Emma) - 4 clients
    ('client13', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'mia.lee@email.com', 'CLIENT', 18, true, true, NOW(), NOW()),
    ('client14', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'noah.walker@email.com', 'CLIENT', 19, true, true, NOW(), NOW()),
    ('client15', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'olivia.hall@email.com', 'CLIENT', 20, true, true, NOW(), NOW()),
    ('client16', '$2b$10$orrN8eTsEPjd/rX4k3pIyOMKDsDU6uq4mQhN8/kdM0oXTG3LZwBNO', 'peter.allen@email.com', 'CLIENT', 21, true, true, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

-- =============================================
-- 2. BANKING_USERS DATABASE - User Profiles
-- =============================================
USE banking_users;

-- Create tables
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(50),
    role VARCHAR(50) NOT NULL,
    managed_by_id BIGINT,
    created_at DATETIME NOT NULL,
    updated_at DATETIME
);

-- Insert user profiles
INSERT INTO users (id, first_name, last_name, email, username, phone, role, managed_by_id, created_at, updated_at)
VALUES 
    -- Admin
    (1, 'System', 'Administrator', 'admin@bank.com', 'admin', '+1-555-0001', 'ADMIN', NULL, NOW(), NOW()),
    
    -- Bankers (all managed by admin)
    (2, 'John', 'Banker', 'john.banker@bank.com', 'banker1', '+1-555-1001', 'BANKER', 1, NOW(), NOW()),
    (3, 'Sarah', 'Williams', 'sarah.williams@bank.com', 'banker2', '+1-555-1002', 'BANKER', 1, NOW(), NOW()),
    (4, 'Michael', 'Chen', 'michael.chen@bank.com', 'banker3', '+1-555-1003', 'BANKER', 1, NOW(), NOW()),
    (5, 'Emma', 'Davis', 'emma.davis@bank.com', 'banker4', '+1-555-1004', 'BANKER', 1, NOW(), NOW()),
    
    -- Clients managed by Banker 1 (John) - 5 clients
    (6, 'Alice', 'Johnson', 'alice.johnson@email.com', 'client1', '+1-555-2001', 'CLIENT', 2, NOW(), NOW()),
    (7, 'Bob', 'Smith', 'bob.smith@email.com', 'client2', '+1-555-2002', 'CLIENT', 2, NOW(), NOW()),
    (8, 'Carol', 'White', 'carol.white@email.com', 'client3', '+1-555-2003', 'CLIENT', 2, NOW(), NOW()),
    (9, 'David', 'Miller', 'david.miller@email.com', 'client4', '+1-555-2004', 'CLIENT', 2, NOW(), NOW()),
    (10, 'Eve', 'Brown', 'eve.brown@email.com', 'client5', '+1-555-2005', 'CLIENT', 2, NOW(), NOW()),
    
    -- Clients managed by Banker 2 (Sarah) - 4 clients
    (11, 'Frank', 'Taylor', 'frank.taylor@email.com', 'client6', '+1-555-2006', 'CLIENT', 3, NOW(), NOW()),
    (12, 'Grace', 'Anderson', 'grace.anderson@email.com', 'client7', '+1-555-2007', 'CLIENT', 3, NOW(), NOW()),
    (13, 'Henry', 'Thomas', 'henry.thomas@email.com', 'client8', '+1-555-2008', 'CLIENT', 3, NOW(), NOW()),
    (14, 'Ivy', 'Martinez', 'ivy.martinez@email.com', 'client9', '+1-555-2009', 'CLIENT', 3, NOW(), NOW()),
    
    -- Clients managed by Banker 3 (Michael) - 3 clients
    (15, 'Jack', 'Wilson', 'jack.wilson@email.com', 'client10', '+1-555-2010', 'CLIENT', 4, NOW(), NOW()),
    (16, 'Kate', 'Garcia', 'kate.garcia@email.com', 'client11', '+1-555-2011', 'CLIENT', 4, NOW(), NOW()),
    (17, 'Liam', 'Rodriguez', 'liam.rodriguez@email.com', 'client12', '+1-555-2012', 'CLIENT', 4, NOW(), NOW()),
    
    -- Clients managed by Banker 4 (Emma) - 4 clients
    (18, 'Mia', 'Lee', 'mia.lee@email.com', 'client13', '+1-555-2013', 'CLIENT', 5, NOW(), NOW()),
    (19, 'Noah', 'Walker', 'noah.walker@email.com', 'client14', '+1-555-2014', 'CLIENT', 5, NOW(), NOW()),
    (20, 'Olivia', 'Hall', 'olivia.hall@email.com', 'client15', '+1-555-2015', 'CLIENT', 5, NOW(), NOW()),
    (21, 'Peter', 'Allen', 'peter.allen@email.com', 'client16', '+1-555-2016', 'CLIENT', 5, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

-- =============================================
-- 3. BANKING_TRANSACTIONS DATABASE
-- =============================================
USE banking_transactions;

-- Create tables
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    iban VARCHAR(34) NOT NULL UNIQUE,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    balance DECIMAL(19, 2) NOT NULL DEFAULT 0.00,
    account_type VARCHAR(50) NOT NULL,
    interest_rate DECIMAL(5, 2) DEFAULT 0.00,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    owner_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME
);

CREATE TABLE IF NOT EXISTS cards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_number VARCHAR(16) NOT NULL UNIQUE,
    expiry_date DATE NOT NULL,
    card_type VARCHAR(50) NOT NULL,
    credit_limit DECIMAL(19, 2),
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    account_id BIGINT UNIQUE,
    owner_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount DECIMAL(19, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    transaction_type VARCHAR(50) NOT NULL,
    source_iban VARCHAR(34),
    destination_iban VARCHAR(34),
    description VARCHAR(255),
    account_id BIGINT NOT NULL,
    interest_amount DECIMAL(19, 2) DEFAULT 0.00,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS account_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    client_id BIGINT NOT NULL,
    reviewed_by BIGINT,
    review_notes TEXT,
    created_at DATETIME NOT NULL,
    reviewed_at DATETIME
);

CREATE TABLE IF NOT EXISTS card_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    card_type VARCHAR(50) NOT NULL,
    monthly_salary DECIMAL(19, 2),
    selected_account_id BIGINT,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    credit_limit DECIMAL(19, 2),
    client_id BIGINT NOT NULL,
    reviewed_by BIGINT,
    review_notes TEXT,
    created_at DATETIME NOT NULL,
    reviewed_at DATETIME
);

-- ---------------------------------------------
-- 3.1 Accounts (with realistic balances)
-- ---------------------------------------------
INSERT INTO accounts (id, iban, currency, balance, account_type, interest_rate, status, owner_id, created_at, updated_at)
VALUES 
    -- Banker 1's Clients (Alice, Bob, Carol, David, Eve)
    -- Alice (client1 - user_id: 6)
    (1, 'AL35202111090000000001234567', 'EUR', 8500.00, 'CURRENT', 2.50, 'ACTIVE', 6, DATE_SUB(NOW(), INTERVAL 90 DAY), NOW()),
    (2, 'AL35202111090000000001234568', 'EUR', 3200.00, 'TECHNICAL', 0.00, 'ACTIVE', 6, DATE_SUB(NOW(), INTERVAL 85 DAY), NOW()),
    
    -- Bob (client2 - user_id: 7)
    (3, 'AL35202111090000000002345678', 'EUR', 12500.00, 'CURRENT', 2.50, 'ACTIVE', 7, DATE_SUB(NOW(), INTERVAL 80 DAY), NOW()),
    (4, 'AL35202111090000000002345679', 'EUR', 8500.00, 'TECHNICAL', 0.00, 'ACTIVE', 7, DATE_SUB(NOW(), INTERVAL 75 DAY), NOW()),
    
    -- Carol (client3 - user_id: 8)
    (5, 'AL35202111090000000003456789', 'EUR', 4500.00, 'CURRENT', 2.50, 'ACTIVE', 8, DATE_SUB(NOW(), INTERVAL 70 DAY), NOW()),
    (6, 'AL35202111090000000003456790', 'EUR', 1800.00, 'TECHNICAL', 0.00, 'ACTIVE', 8, DATE_SUB(NOW(), INTERVAL 65 DAY), NOW()),
    
    -- David (client4 - user_id: 9)
    (7, 'AL35202111090000000004567890', 'EUR', 22000.00, 'CURRENT', 3.00, 'ACTIVE', 9, DATE_SUB(NOW(), INTERVAL 60 DAY), NOW()),
    (8, 'AL35202111090000000004567891', 'EUR', 12000.00, 'TECHNICAL', 0.00, 'ACTIVE', 9, DATE_SUB(NOW(), INTERVAL 55 DAY), NOW()),
    
    -- Eve (client5 - user_id: 10)
    (9, 'AL35202111090000000005678901', 'EUR', 6800.00, 'CURRENT', 2.50, 'ACTIVE', 10, DATE_SUB(NOW(), INTERVAL 50 DAY), NOW()),
    (10, 'AL35202111090000000005678902', 'EUR', 2500.00, 'TECHNICAL', 0.00, 'ACTIVE', 10, DATE_SUB(NOW(), INTERVAL 45 DAY), NOW()),
    
    -- Banker 2's Clients (Frank, Grace, Henry, Ivy)
    -- Frank (client6 - user_id: 11)
    (11, 'AL35202111090000000006789012', 'EUR', 15000.00, 'CURRENT', 3.00, 'ACTIVE', 11, DATE_SUB(NOW(), INTERVAL 40 DAY), NOW()),
    (12, 'AL35202111090000000006789013', 'EUR', 5000.00, 'TECHNICAL', 0.00, 'ACTIVE', 11, DATE_SUB(NOW(), INTERVAL 35 DAY), NOW()),
    
    -- Grace (client7 - user_id: 12)
    (13, 'AL35202111090000000007890123', 'EUR', 9200.00, 'CURRENT', 2.50, 'ACTIVE', 12, DATE_SUB(NOW(), INTERVAL 30 DAY), NOW()),
    (14, 'AL35202111090000000007890124', 'EUR', 3800.00, 'TECHNICAL', 0.00, 'ACTIVE', 12, DATE_SUB(NOW(), INTERVAL 25 DAY), NOW()),
    
    -- Henry (client8 - user_id: 13)
    (15, 'AL35202111090000000008901234', 'EUR', 5500.00, 'CURRENT', 2.50, 'ACTIVE', 13, DATE_SUB(NOW(), INTERVAL 20 DAY), NOW()),
    (16, 'AL35202111090000000008901235', 'EUR', 2200.00, 'TECHNICAL', 0.00, 'ACTIVE', 13, DATE_SUB(NOW(), INTERVAL 15 DAY), NOW()),
    
    -- Ivy (client9 - user_id: 14)
    (17, 'AL35202111090000000009012345', 'EUR', 18000.00, 'CURRENT', 3.00, 'ACTIVE', 14, DATE_SUB(NOW(), INTERVAL 10 DAY), NOW()),
    (18, 'AL35202111090000000009012346', 'EUR', 7500.00, 'TECHNICAL', 0.00, 'ACTIVE', 14, DATE_SUB(NOW(), INTERVAL 8 DAY), NOW()),
    
    -- Banker 3's Clients (Jack, Kate, Liam)
    -- Jack (client10 - user_id: 15)
    (19, 'AL35202111090000000000123456', 'EUR', 11000.00, 'CURRENT', 2.50, 'ACTIVE', 15, DATE_SUB(NOW(), INTERVAL 6 DAY), NOW()),
    (20, 'AL35202111090000000000123457', 'EUR', 4200.00, 'TECHNICAL', 0.00, 'ACTIVE', 15, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
    
    -- Kate (client11 - user_id: 16)
    (21, 'AL35202111090000000000234567', 'EUR', 7500.00, 'CURRENT', 2.50, 'ACTIVE', 16, DATE_SUB(NOW(), INTERVAL 4 DAY), NOW()),
    (22, 'AL35202111090000000000234568', 'EUR', 2800.00, 'TECHNICAL', 0.00, 'ACTIVE', 16, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
    
    -- Liam (client12 - user_id: 17)
    (23, 'AL35202111090000000000345678', 'EUR', 13500.00, 'CURRENT', 3.00, 'ACTIVE', 17, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
    (24, 'AL35202111090000000000345679', 'EUR', 6000.00, 'TECHNICAL', 0.00, 'ACTIVE', 17, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
    
    -- Banker 4's Clients (Mia, Noah, Olivia, Peter)
    -- Mia (client13 - user_id: 18)
    (25, 'AL35202111090000000000456789', 'EUR', 6200.00, 'CURRENT', 2.50, 'ACTIVE', 18, NOW(), NOW()),
    (26, 'AL35202111090000000000456790', 'EUR', 1900.00, 'TECHNICAL', 0.00, 'ACTIVE', 18, NOW(), NOW()),
    
    -- Noah (client14 - user_id: 19)
    (27, 'AL35202111090000000000567890', 'EUR', 9800.00, 'CURRENT', 2.50, 'ACTIVE', 19, NOW(), NOW()),
    (28, 'AL35202111090000000000567891', 'EUR', 3500.00, 'TECHNICAL', 0.00, 'ACTIVE', 19, NOW(), NOW()),
    
    -- Olivia (client15 - user_id: 20)
    (29, 'AL35202111090000000000678901', 'EUR', 14500.00, 'CURRENT', 3.00, 'ACTIVE', 20, NOW(), NOW()),
    (30, 'AL35202111090000000000678902', 'EUR', 5500.00, 'TECHNICAL', 0.00, 'ACTIVE', 20, NOW(), NOW()),
    
    -- Peter (client16 - user_id: 21)
    (31, 'AL35202111090000000000789012', 'EUR', 5200.00, 'CURRENT', 2.50, 'ACTIVE', 21, NOW(), NOW()),
    (32, 'AL35202111090000000000789013', 'EUR', 2100.00, 'TECHNICAL', 0.00, 'ACTIVE', 21, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

-- ---------------------------------------------
-- 3.2 Cards (Debit and Credit cards)
-- ---------------------------------------------
INSERT INTO cards (id, card_number, expiry_date, card_type, credit_limit, status, account_id, owner_id, created_at, updated_at)
VALUES 
    -- Banker 1's Clients Cards
    -- Alice's cards
    (1, '4532123456781001', '2027-12-31', 'DEBIT', NULL, 'ACTIVE', 1, 6, DATE_SUB(NOW(), INTERVAL 85 DAY), NOW()),
    (2, '4532123456781002', '2027-12-31', 'DEBIT', NULL, 'ACTIVE', 2, 6, DATE_SUB(NOW(), INTERVAL 80 DAY), NOW()),
    
    -- Bob's cards
    (3, '4532123456782001', '2028-06-30', 'DEBIT', NULL, 'ACTIVE', 3, 7, DATE_SUB(NOW(), INTERVAL 75 DAY), NOW()),
    (4, '5432123456782002', '2028-06-30', 'CREDIT', 8000.00, 'ACTIVE', 4, 7, DATE_SUB(NOW(), INTERVAL 70 DAY), NOW()),
    
    -- Carol's cards
    (5, '4532123456783001', '2028-12-31', 'DEBIT', NULL, 'ACTIVE', 5, 8, DATE_SUB(NOW(), INTERVAL 65 DAY), NOW()),
    
    -- David's cards
    (6, '4532123456784001', '2028-09-30', 'DEBIT', NULL, 'ACTIVE', 7, 9, DATE_SUB(NOW(), INTERVAL 55 DAY), NOW()),
    (7, '5432123456784002', '2028-09-30', 'CREDIT', 15000.00, 'ACTIVE', 8, 9, DATE_SUB(NOW(), INTERVAL 50 DAY), NOW()),
    
    -- Eve's cards
    (8, '4532123456785001', '2028-03-31', 'DEBIT', NULL, 'ACTIVE', 9, 10, DATE_SUB(NOW(), INTERVAL 45 DAY), NOW()),
    
    -- Banker 2's Clients Cards
    -- Frank's cards
    (9, '4532123456786001', '2028-11-30', 'DEBIT', NULL, 'ACTIVE', 11, 11, DATE_SUB(NOW(), INTERVAL 35 DAY), NOW()),
    (10, '5432123456786002', '2028-11-30', 'CREDIT', 12000.00, 'ACTIVE', 12, 11, DATE_SUB(NOW(), INTERVAL 30 DAY), NOW()),
    
    -- Grace's cards
    (11, '4532123456787001', '2028-07-31', 'DEBIT', NULL, 'ACTIVE', 13, 12, DATE_SUB(NOW(), INTERVAL 25 DAY), NOW()),
    
    -- Henry's cards
    (12, '4532123456788001', '2028-05-31', 'DEBIT', NULL, 'ACTIVE', 15, 13, DATE_SUB(NOW(), INTERVAL 15 DAY), NOW()),
    
    -- Ivy's cards
    (13, '4532123456789001', '2028-10-31', 'DEBIT', NULL, 'ACTIVE', 17, 14, DATE_SUB(NOW(), INTERVAL 8 DAY), NOW()),
    (14, '5432123456789002', '2028-10-31', 'CREDIT', 18000.00, 'ACTIVE', 18, 14, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
    
    -- Banker 3's Clients Cards
    -- Jack's cards
    (15, '4532123456780101', '2028-08-31', 'DEBIT', NULL, 'ACTIVE', 19, 15, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW()),
    (16, '5432123456780102', '2028-08-31', 'CREDIT', 10000.00, 'ACTIVE', 20, 15, DATE_SUB(NOW(), INTERVAL 4 DAY), NOW()),
    
    -- Kate's cards
    (17, '4532123456780201', '2028-04-30', 'DEBIT', NULL, 'ACTIVE', 21, 16, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),
    
    -- Liam's cards
    (18, '4532123456780301', '2028-12-31', 'DEBIT', NULL, 'ACTIVE', 23, 17, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),
    (19, '5432123456780302', '2028-12-31', 'CREDIT', 14000.00, 'ACTIVE', 24, 17, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
    
    -- Banker 4's Clients Cards
    -- Mia's cards
    (20, '4532123456780401', '2028-06-30', 'DEBIT', NULL, 'ACTIVE', 25, 18, NOW(), NOW()),
    
    -- Noah's cards
    (21, '4532123456780501', '2028-09-30', 'DEBIT', NULL, 'ACTIVE', 27, 19, NOW(), NOW()),
    
    -- Olivia's cards
    (22, '4532123456780601', '2028-11-30', 'DEBIT', NULL, 'ACTIVE', 29, 20, NOW(), NOW()),
    (23, '5432123456780602', '2028-11-30', 'CREDIT', 16000.00, 'ACTIVE', 30, 20, NOW(), NOW()),
    
    -- Peter's cards
    (24, '4532123456780701', '2028-02-28', 'DEBIT', NULL, 'ACTIVE', 31, 21, NOW(), NOW())
ON DUPLICATE KEY UPDATE updated_at = NOW();

-- ---------------------------------------------
-- 3.3 Sample Transactions (Realistic history)
-- ---------------------------------------------
INSERT INTO transactions (amount, currency, transaction_type, source_iban, destination_iban, description, account_id, interest_amount, created_at)
VALUES 
    -- Initial deposits for all accounts
    (10000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000001234567', 'Initial deposit - Alice Current', 1, 0.00, DATE_SUB(NOW(), INTERVAL 90 DAY)),
    (5000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000001234568', 'Initial deposit - Alice Technical', 2, 0.00, DATE_SUB(NOW(), INTERVAL 85 DAY)),
    (15000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000002345678', 'Initial deposit - Bob Current', 3, 0.00, DATE_SUB(NOW(), INTERVAL 80 DAY)),
    (10000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000002345679', 'Initial deposit - Bob Technical', 4, 0.00, DATE_SUB(NOW(), INTERVAL 75 DAY)),
    (5000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000003456789', 'Initial deposit - Carol Current', 5, 0.00, DATE_SUB(NOW(), INTERVAL 70 DAY)),
    (2000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000003456790', 'Initial deposit - Carol Technical', 6, 0.00, DATE_SUB(NOW(), INTERVAL 65 DAY)),
    (25000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000004567890', 'Initial deposit - David Current', 7, 0.00, DATE_SUB(NOW(), INTERVAL 60 DAY)),
    (15000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000004567891', 'Initial deposit - David Technical', 8, 0.00, DATE_SUB(NOW(), INTERVAL 55 DAY)),
    (8000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000005678901', 'Initial deposit - Eve Current', 9, 0.00, DATE_SUB(NOW(), INTERVAL 50 DAY)),
    (3000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000005678902', 'Initial deposit - Eve Technical', 10, 0.00, DATE_SUB(NOW(), INTERVAL 45 DAY)),
    (18000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000006789012', 'Initial deposit - Frank Current', 11, 0.00, DATE_SUB(NOW(), INTERVAL 40 DAY)),
    (6000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000006789013', 'Initial deposit - Frank Technical', 12, 0.00, DATE_SUB(NOW(), INTERVAL 35 DAY)),
    (10000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000007890123', 'Initial deposit - Grace Current', 13, 0.00, DATE_SUB(NOW(), INTERVAL 30 DAY)),
    (4000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000007890124', 'Initial deposit - Grace Technical', 14, 0.00, DATE_SUB(NOW(), INTERVAL 25 DAY)),
    (6000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000008901234', 'Initial deposit - Henry Current', 15, 0.00, DATE_SUB(NOW(), INTERVAL 20 DAY)),
    (2500.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000008901235', 'Initial deposit - Henry Technical', 16, 0.00, DATE_SUB(NOW(), INTERVAL 15 DAY)),
    (20000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000009012345', 'Initial deposit - Ivy Current', 17, 0.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
    (8000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000009012346', 'Initial deposit - Ivy Technical', 18, 0.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
    (12000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000123456', 'Initial deposit - Jack Current', 19, 0.00, DATE_SUB(NOW(), INTERVAL 6 DAY)),
    (5000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000123457', 'Initial deposit - Jack Technical', 20, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (8000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000234567', 'Initial deposit - Kate Current', 21, 0.00, DATE_SUB(NOW(), INTERVAL 4 DAY)),
    (3000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000234568', 'Initial deposit - Kate Technical', 22, 0.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (15000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000345678', 'Initial deposit - Liam Current', 23, 0.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (7000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000345679', 'Initial deposit - Liam Technical', 24, 0.00, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (7000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000456789', 'Initial deposit - Mia Current', 25, 0.00, NOW()),
    (2000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000456790', 'Initial deposit - Mia Technical', 26, 0.00, NOW()),
    (11000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000567890', 'Initial deposit - Noah Current', 27, 0.00, NOW()),
    (4000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000567891', 'Initial deposit - Noah Technical', 28, 0.00, NOW()),
    (16000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000678901', 'Initial deposit - Olivia Current', 29, 0.00, NOW()),
    (6000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000678902', 'Initial deposit - Olivia Technical', 30, 0.00, NOW()),
    (6000.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000789012', 'Initial deposit - Peter Current', 31, 0.00, NOW()),
    (2500.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000789013', 'Initial deposit - Peter Technical', 32, 0.00, NOW()),
    
    -- Salary deposits (monthly)
    (3500.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000001234567', 'Salary - December 2024', 1, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (4200.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000002345678', 'Salary - December 2024', 3, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (2800.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000003456789', 'Salary - December 2024', 5, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (5500.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000004567890', 'Salary - December 2024', 7, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (3800.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000005678901', 'Salary - December 2024', 9, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (4800.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000006789012', 'Salary - December 2024', 11, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (3200.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000007890123', 'Salary - December 2024', 13, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (2900.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000008901234', 'Salary - December 2024', 15, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (6200.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000009012345', 'Salary - December 2024', 17, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (4500.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000123456', 'Salary - December 2024', 19, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (3600.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000234567', 'Salary - December 2024', 21, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (5200.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000345678', 'Salary - December 2024', 23, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (3100.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000456789', 'Salary - December 2024', 25, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (4100.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000567890', 'Salary - December 2024', 27, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (5800.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000678901', 'Salary - December 2024', 29, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    (2700.00, 'EUR', 'CREDIT', NULL, 'AL35202111090000000000789012', 'Salary - December 2024', 31, 0.00, DATE_SUB(NOW(), INTERVAL 5 DAY)),
    
    -- Transfers between accounts
    (500.00, 'EUR', 'DEBIT', 'AL35202111090000000001234567', 'AL35202111090000000002345678', 'Payment for services', 1, 0.00, DATE_SUB(NOW(), INTERVAL 10 DAY)),
    (1200.00, 'EUR', 'DEBIT', 'AL35202111090000000002345678', 'AL35202111090000000004567890', 'Loan repayment', 3, 0.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
    (300.00, 'EUR', 'DEBIT', 'AL35202111090000000003456789', 'AL35202111090000000005678901', 'Birthday gift', 5, 0.00, DATE_SUB(NOW(), INTERVAL 7 DAY)),
    (800.00, 'EUR', 'DEBIT', 'AL35202111090000000004567890', 'AL35202111090000000006789012', 'Business payment', 7, 0.00, DATE_SUB(NOW(), INTERVAL 6 DAY)),
    (150.00, 'EUR', 'DEBIT', 'AL35202111090000000005678901', 'AL35202111090000000007890123', 'Coffee shop payment', 9, 0.00, DATE_SUB(NOW(), INTERVAL 4 DAY)),
    (950.00, 'EUR', 'DEBIT', 'AL35202111090000000006789012', 'AL35202111090000000009012345', 'Rent payment', 11, 0.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
    (250.00, 'EUR', 'DEBIT', 'AL35202111090000000007890123', 'AL35202111090000000000123456', 'Utility bill', 13, 0.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (600.00, 'EUR', 'DEBIT', 'AL35202111090000000009012345', 'AL35202111090000000000345678', 'Investment transfer', 17, 0.00, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    
    -- ATM withdrawals
    (200.00, 'EUR', 'DEBIT', 'AL35202111090000000001234567', NULL, 'ATM withdrawal', 1, 0.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
    (500.00, 'EUR', 'DEBIT', 'AL35202111090000000002345678', NULL, 'ATM withdrawal', 3, 0.00, DATE_SUB(NOW(), INTERVAL 1 DAY)),
    (100.00, 'EUR', 'DEBIT', 'AL35202111090000000003456789', NULL, 'ATM withdrawal', 5, 0.00, NOW()),
    (300.00, 'EUR', 'DEBIT', 'AL35202111090000000004567890', NULL, 'ATM withdrawal', 7, 0.00, NOW()),
    (150.00, 'EUR', 'DEBIT', 'AL35202111090000000005678901', NULL, 'ATM withdrawal', 9, 0.00, NOW()),
    (400.00, 'EUR', 'DEBIT', 'AL35202111090000000006789012', NULL, 'ATM withdrawal', 11, 0.00, NOW()),
    (250.00, 'EUR', 'DEBIT', 'AL35202111090000000007890123', NULL, 'ATM withdrawal', 13, 0.00, NOW()),
    (180.00, 'EUR', 'DEBIT', 'AL35202111090000000008901234', NULL, 'ATM withdrawal', 15, 0.00, NOW()),
    (350.00, 'EUR', 'DEBIT', 'AL35202111090000000009012345', NULL, 'ATM withdrawal', 17, 0.00, NOW()),
    (220.00, 'EUR', 'DEBIT', 'AL35202111090000000000123456', NULL, 'ATM withdrawal', 19, 0.00, NOW()),
    (120.00, 'EUR', 'DEBIT', 'AL35202111090000000000234567', NULL, 'ATM withdrawal', 21, 0.00, NOW()),
    (280.00, 'EUR', 'DEBIT', 'AL35202111090000000000345678', NULL, 'ATM withdrawal', 23, 0.00, NOW()),
    (190.00, 'EUR', 'DEBIT', 'AL35202111090000000000456789', NULL, 'ATM withdrawal', 25, 0.00, NOW()),
    (160.00, 'EUR', 'DEBIT', 'AL35202111090000000000567890', NULL, 'ATM withdrawal', 27, 0.00, NOW()),
    (240.00, 'EUR', 'DEBIT', 'AL35202111090000000000678901', NULL, 'ATM withdrawal', 29, 0.00, NOW()),
    (110.00, 'EUR', 'DEBIT', 'AL35202111090000000000789012', NULL, 'ATM withdrawal', 31, 0.00, NOW());

-- =============================================
-- SUMMARY
-- =============================================
-- 
-- Created Users:
-- +----------+------------------+------------+-------------+---------------+
-- | Username | Name             | Role       | Managed By  | User ID       |
-- +----------+------------------+------------+-------------+---------------+
-- | admin    | System Admin     | ADMIN      | -           | 1             |
-- | banker1  | John Banker      | BANKER     | admin       | 2             |
-- | banker2  | Sarah Williams   | BANKER     | admin       | 3             |
-- | banker3  | Michael Chen     | BANKER     | admin       | 4             |
-- | banker4  | Emma Davis       | BANKER     | admin       | 5             |
-- | client1  | Alice Johnson    | CLIENT     | banker1     | 6             |
-- | client2  | Bob Smith        | CLIENT     | banker1     | 7             |
-- | client3  | Carol White      | CLIENT     | banker1     | 8             |
-- | client4  | David Miller     | CLIENT     | banker1     | 9             |
-- | client5  | Eve Brown        | CLIENT     | banker1     | 10            |
-- | client6  | Frank Taylor     | CLIENT     | banker2     | 11            |
-- | client7  | Grace Anderson   | CLIENT     | banker2     | 12            |
-- | client8  | Henry Thomas     | CLIENT     | banker2     | 13            |
-- | client9  | Ivy Martinez     | CLIENT     | banker2     | 14            |
-- | client10 | Jack Wilson      | CLIENT     | banker3     | 15            |
-- | client11 | Kate Garcia      | CLIENT     | banker3     | 16            |
-- | client12 | Liam Rodriguez   | CLIENT     | banker3     | 17            |
-- | client13 | Mia Lee          | CLIENT     | banker4     | 18            |
-- | client14 | Noah Walker      | CLIENT     | banker4     | 19            |
-- | client15 | Olivia Hall      | CLIENT     | banker4     | 20            |
-- | client16 | Peter Allen      | CLIENT     | banker4     | 21            |
-- +----------+------------------+------------+-------------+---------------+
--
-- Client Distribution:
-- - Banker 1 (John): 5 clients (Alice, Bob, Carol, David, Eve)
-- - Banker 2 (Sarah): 4 clients (Frank, Grace, Henry, Ivy)
-- - Banker 3 (Michael): 3 clients (Jack, Kate, Liam)
-- - Banker 4 (Emma): 4 clients (Mia, Noah, Olivia, Peter)
-- Total: 16 clients across 4 bankers
--
-- Created Accounts:
-- - 32 accounts total (2 per client: CURRENT + TECHNICAL)
-- - Total balance: ~€200,000+ across all accounts
-- - Various interest rates (2.5% and 3.0%)
--
-- Created Cards:
-- - 24 cards total
-- - 16 Debit cards
-- - 8 Credit cards with varying limits (€8k - €18k)
--
-- Created Transactions:
-- - 32 Initial deposits
-- - 16 Salary deposits (December 2024)
-- - 8 Transfers between accounts
-- - 16 ATM withdrawals
-- Total: 72 transactions
-- =============================================

SELECT 'Seed data inserted successfully!' AS Status;
