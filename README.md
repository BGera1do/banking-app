# 🏦 Banking Application - Microservices Architecture

A comprehensive banking application built with **Spring Boot microservices** and **React** frontend, featuring account management, transactions, and card services.

## 📋 Table of Contents

- [Architecture](#architecture)
- [Technologies](#technologies)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Seed Data](#seed-data)
- [API Documentation](#api-documentation)
- [User Roles & Permissions](#user-roles--permissions)

## 🏗️ Architecture

The application follows a **microservices architecture** with the following components:

```
┌─────────────┐
│   React     │
│  Frontend   │ (Port 5173)
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ API Gateway │ (Port 8080)
└──────┬──────┘
       │
       ├──────────────┬──────────────┬
       ▼              ▼              ▼
┌────────────┐ ┌────────────┐ ┌────────────┐
│   Auth     │ │   User     │ │Transaction │
│  Service   │ │  Service   │ │  Service   │
│ (Port 8081)│ │ (Port 8082)│ │ (Port 8083)│
└──────┬─────┘ └──────┬─────┘ └──────┬─────┘
       │              │              │
       ▼              ▼              ▼
┌────────────┐ ┌────────────┐ ┌────────────┐
│ banking_   │ │ banking_   │ │ banking_   │
│   auth     │ │   user     │ │transaction │
│   (DB)     │ │   (DB)     │ │   (DB)     │
└────────────┘ └────────────┘ └────────────┘
```

**Each microservice has its own dedicated database** following the database-per-service pattern for complete data isolation and independence.

## 🛠️ Technologies

### Backend

- **Java 17**
- **Spring Boot 3.x**
- **Spring Cloud Gateway** - API Gateway & routing
- **Spring Security** - Authentication & authorization
- **JWT** - Token-based authentication
- **Spring Data JPA** - Database access
- **MySQL 8.0** - Database
- **Maven** - Build tool
- **Lombok** - Reduce boilerplate code

### Frontend

- **React 19**
- **Vite** - Build tool
- **Axios** - HTTP client
- **React Router** - Routing
- **React Query (TanStack Query)** - Data fetching

## 📁 Project Structure

```
banking_app/
├── api-gateway/                 # API Gateway service (Port 8080)
├── banking-auth-service/        # Authentication service (Port 8081)
├── banking-user-service/        # User management service (Port 8082)
├── banking-transaction-service/ # Transaction & account service (Port 8083)
├── banking-common/              # Shared utilities and DTOs
├── banking-app/                 # React frontend (Port 5173)
├── docker-compose.yml           # Docker configuration
├── seeds.sql                    # Database seed data
└── README.md                    # This file
```

### Service Details

#### 🔐 Auth Service (Port 8081)

- User authentication (login/logout)
- JWT token generation and validation
- Refresh token management
- Password management
- Database: `banking_auth`

#### 👥 User Service (Port 8082)

- User CRUD operations
- Admin manages bankers
- Bankers manage clients
- User profile management
- Database: `banking_user`

#### 💰 Transaction Service (Port 8083)

- Account management
- Money transfers
- Deposits and withdrawals
- Card management (debit/credit)
- Transaction history
- Database: `banking_transaction`

## ✅ Prerequisites

- **Java 17** or higher
- **Node.js 18** or higher
- **Maven 3.6** or higher
- **Docker & Docker Compose** (optional, for MySQL)
- **MySQL 8.0** (or use Docker)

## 🚀 Getting Started

### 1. Start MySQL Database

**Option A: Local MySQL**

Create the databases manually:

```sql
CREATE DATABASE IF NOT EXISTS banking_auth;
CREATE DATABASE IF NOT EXISTS banking_users;
CREATE DATABASE IF NOT EXISTS banking_transactions;
```

**Option B: Using Docker **

```bash
docker-compose up -d
```

### 2. Start Backend Services

Open **4 separate terminals** and run each service:

**Terminal 1: Auth Service**

```bash
cd banking-auth-service
./mvnw spring-boot:run
```

**Terminal 2: User Service**

```bash
cd banking-user-service
./mvnw spring-boot:run
```

**Terminal 3: Transaction Service**

```bash
cd banking-transaction-service
./mvnw spring-boot:run
```

**Terminal 4: API Gateway**

```bash
cd api-gateway
./mvnw spring-boot:run
```

Wait for all services to start (check logs for "Started Application" message).

### 3. Start Frontend

```bash
cd banking-app
npm install
npm run dev
```

Frontend will be available at `http://localhost:5173`

### 4. Seed Test Data

The application comes with a **seeds.sql** file that creates test users, accounts with money, cards, and transactions.

> ⚠️ **IMPORTANT:** Run the seed script AFTER all services have started at least once (so that Hibernate creates the database tables).

**Using local MySQL:**

```bash
mysql -u root -proot -h localhost < seeds.sql
```

**Using Docker:**

```bash
docker exec -i banking-mysql mysql -u root -proot < seeds.sql
```

## 🌱 Seed Data

The `seeds.sql` file creates comprehensive test data for development and testing.

### Seeded Users

| Username | Password  | Role   | Managed By |
| -------- | --------- | ------ | ---------- |
| admin    | admin123  | Admin  | -          |
| banker1  | banker123 | Banker | admin      |
| banker2  | banker123 | Banker | admin      |
| client1  | client123 | Client | banker1    |
| client2  | client123 | Client | banker1    |
| client3  | client123 | Client | banker2    |

### Seeded Accounts (with Balances!)

| Owner             | Account Type | Balance    | IBAN                         |
| ----------------- | ------------ | ---------- | ---------------------------- |
| Alice (client1)   | CURRENT      | €5,000.00  | AL35202111090000000001234567 |
| Alice (client1)   | TECHNICAL    | €2,500.00  | AL35202111090000000001234568 |
| Bob (client2)     | CURRENT      | €10,000.00 | AL35202111090000000002345678 |
| Bob (client2)     | TECHNICAL    | €7,500.00  | AL35202111090000000002345679 |
| Charlie (client3) | CURRENT      | €15,000.00 | AL35202111090000000003456789 |
| Charlie (client3) | TECHNICAL    | €3,000.00  | AL35202111090000000003456790 |

**Total Balance: €43,000.00**

### Seeded Cards

- **4 Debit Cards** (one per savings account)
- **2 Credit Cards** (Bob: €5k limit, Charlie: €10k limit)

### Seeded Transactions

- 6 Initial deposits
- 3 Salary deposits
- 3 Transfers between accounts
- 3 ATM Withdrawals

## 🔑 User Roles & Permissions

### 👨‍💼 Admin

- ✅ Manage bankers (create, update, delete)
- ✅ View all users
- ❌ Cannot create clients directly

### 🏦 Banker

- ✅ Manage clients (create, update, delete)
- ✅ View client accounts
- ✅ Approve/reject account requests
- ✅ Approve/reject card requests
- ✅ View all transactions
- ❌ Cannot manage other bankers

### 👤 Client

- ✅ View own accounts
- ✅ Request new accounts
- ✅ Request new cards
- ✅ Transfer money between accounts
- ✅ View transaction history
- ❌ Cannot view other clients' data

## 📡 API Documentation

### Base URLs

- **API Gateway:** `http://localhost:8080`
- **Auth Service:** `http://localhost:8081`
- **User Service:** `http://localhost:8082`
- **Transaction Service:** `http://localhost:8083`

### Key Endpoints

#### Authentication

```
POST /api/auth/login          # Login
POST /api/auth/logout         # Logout
POST /api/auth/register       # Register credentials
POST /api/auth/refresh        # Refresh token
GET  /api/auth/validate       # Validate token
PUT  /api/auth/password       # Change password
```

#### Users

```
GET  /api/users/me            # Get current user
PUT  /api/users/me            # Update current user
GET  /api/admin/bankers       # Get all bankers (Admin only)
POST /api/admin/bankers       # Create banker (Admin only)
GET  /api/banker/clients      # Get clients (Banker only)
POST /api/banker/clients      # Create client (Banker only)
```

#### Accounts & Transactions

```
GET  /api/accounts            # Get user accounts
POST /api/accounts            # Request new account
GET  /api/transactions        # Get transactions
POST /api/transactions/transfer   # Transfer money
POST /api/transactions/deposit    # Deposit money
POST /api/transactions/withdraw   # Withdraw money
```

#### Cards

```
GET  /api/cards               # Get user cards
POST /api/cards               # Request new card
```

## 🔧 Configuration

### Environment Variables

Each service can be configured via `application.properties` or environment variables:

**Auth Service:**

- `SERVER_PORT=8081`
- `MYSQL_HOST=localhost:3306`
- `MYSQL_DATABASE=banking_auth`
- `JWT_SECRET=your-secret-key`
- `JWT_EXPIRATION=3600000`

**User Service:**

- `SERVER_PORT=8082`
- `MYSQL_DATABASE=banking_user`
- `AUTH_SERVICE_URL=http://localhost:8081`

**Transaction Service:**

- `SERVER_PORT=8083`
- `MYSQL_DATABASE=banking_transaction`

## 🐛 Troubleshooting

### Database Connection Issues

```bash
# Check if MySQL is running
docker ps

# Restart MySQL
docker-compose restart mysql

# Check MySQL logs
docker logs banking-mysql
```

### Service Won't Start

```bash
# Clean and rebuild
./mvnw clean install

# Check port availability
lsof -i :8080  # Check if port is in use
```

### Frontend Issues

```bash
# Clear node modules and reinstall
rm -rf node_modules package-lock.json
npm install

# Clear Vite cache
rm -rf node_modules/.vite
npm run dev
```

### Seeds Not Working

If the seeds fail, ensure:

1. All services have started at least once (tables must exist)
2. You're connecting to the correct MySQL instance
3. Check for duplicate key errors (run seed only once or use `ON DUPLICATE KEY UPDATE`)

```bash
# Verify tables exist
mysql -u root -proot -e "USE banking_transactions; SHOW TABLES;"
```

## 📝 License

This project is for educational purposes.

## 👥 Contributors

Developed as a microservices banking application demo.

---

**Happy Banking! 🏦💰**
