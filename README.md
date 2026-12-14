<img width="1344" height="756" alt="image" src="https://github.com/user-attachments/assets/e92cf786-603f-4b1d-9d1e-fd13f3e04457" />


# UBank
UBank  -  A modular banking solution combining legacy COBOL batch/online components with a Spring Boot microservice layer. The backend exposes secure REST endpoints for account operations, transactions, ledger updates, and reporting.

# 🏦 Hybrid REST/SOAP Banking System

A professional banking application implementing both REST and SOAP architectures for different use cases.

## 📋 Table of Contents

- [Architecture Overview](#architecture-overview)
- [Technologies Used](#technologies-used)
- [Project Structure](#project-structure)
- [Features](#features)
- [Installation & Setup](#installation--setup)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Design Decisions](#design-decisions)
- [Security & Compliance](#security--compliance)

---

## 🛡️ Security & Compliance (ISO 20022, PCI-DSS, AML)

This project adheres to strict banking standards to ensure security and regulatory compliance.

### ✅ Implemented Standards
- **PCI-DSS (Payment Card Industry Data Security Standard)**:
  - **Encryption**: Sensitive card data (PAN, CVV) is encrypted in the database using AES-256.
  - **Masking**: API responses only show the last 4 digits of cards.
- **AML (Anti-Money Laundering)**:
  - **Threshold Alerts**: Automatic flagging of transactions exceeding **10,000 €**.
  - **KYC**: Customer identity verification and credibility scoring.
- **SEPA (Single Euro Payments Area)**:
  - IBAN validation and standard transfer formats.

### 🚧 Roadmap (Upcoming)
- **ISO 20022**: Native XML message support (`pain.001`, `camt.053`).
- **PSD2**: Strong Customer Authentication (MFA) integration.
- **COBOL Integration**: Legacy batch processing simulation.

---

## 🏗️ Architecture Overview

This project implements a **hybrid architecture** combining REST and SOAP:

```
┌─────────────────────────────────────────────────┐
│            Client Applications                  │
│  (Web, Mobile, Legacy Systems, ERP)             │
└───────────────┬─────────────────┬───────────────┘
                │                 │
        ┌───────▼────────┐ ┌──────▼─────────┐
        │  REST API      │ │   SOAP API     │
        │ (CRUD ops)     │ │ (Transactions) │
        └───────┬────────┘ └─────┬──────────┘
                │                │
                └────────────────┘
                        │
                ┌───────▼────────┐
                │ Service Layer  │
                │(Business Logic)│
                └───────┬────────┘
                        │
                ┌───────▼────────┐
                │  Data Layer    │
                │ (JPA/Hibernate)│
                └───────┬────────┘
                        │
                ┌───────▼────────┐
                │    Database    │
                └────────────────┘
```

### Why Hybrid?

- **REST** → Modern, simple CRUD operations (Accounts, Customers, Cards, Branches)
- **SOAP** → Secure, transactional operations (Deposit, Withdraw, Transfer)

---

## 🛠️ Technologies Used

| Technology | Version | Purpose |
|------------|---------|---------|
| Java       |    21+  | Core language |
| Spring Boot| 3.x    | Framework |
| Spring Web | - | REST API |
| Spring Web Services | - | SOAP API |
| Spring Data JPA | - | Data persistence |
| Hibernate | - | ORM |
| MySQL/PostgreSQL | - | Database |
| WSDL4J | - | SOAP WSDL generation |
| Maven | - | Build tool |
| JUnit 5 | - | Testing |
| Mockito | - | Mocking framework |

---

## 📁 Project Structure

```
src/main/java/com/banking/core/
├── controller/              # REST Controllers
│   ├── AccountController.java
│   ├── CustomerController.java
│   ├── CardController.java
│   └── BankBranchController.java
├── soap/                    # SOAP Layer
│   ├── WebServiceConfig.java
│   ├── TransactionEndpoint.java
│   └── model/              # JAXB Generated Classes
├── service/                 # Business Logic (Shared)
│   ├── IAccountService.java
│   ├── ICustomerService.java
│   ├── ICardService.java
│   ├── IBankBranchService.java
│   └── impl/
│       ├── AccountServiceImpl.java
│       ├── CustomerServiceImpl.java
│       ├── CardServiceImpl.java
│       └── BankBranchServiceImpl.java
├── repository/              # Data Access Layer
│   ├── AccountRepository.java
│   ├── CustomerRepository.java
│   ├── CardRepository.java
│   └── BankBranchRepository.java
├── entity/                  # JPA Entities
│   ├── Account.java
│   ├── Customer.java
│   ├── Card.java
│   ├── BankBranch.java
│   └── Transaction.java
└── enums/
    └── TransactionType.java

src/main/resources/
├── xsd/
│   └── transactions.xsd     # SOAP Schema Definition
└── application.properties

src/test/java/
└── com/banking/core/
    └── service/
        └── AccountServiceTest.java
```

---

## ✨ Features

### REST API (CRUD Operations)

#### Accounts
- Create account
- Get account by IBAN
- Update account
- Delete account
- Get accounts by customer

#### Customers
- Create customer
- Get customer by ID
- Update customer
- Delete customer
- Find customer by email

#### Cards
- Create card
- Get card by number
- Update card
- Delete card
- Get cards by account

#### Bank Branches
- Create branch
- Get branch by code
- Update branch
- Delete branch
- List all branches

### SOAP API (Financial Transactions)

- **Deposit**: Add money to account
- **Withdraw**: Remove money from account
- **Transfer**: Move money between accounts

---

## 🚀 Installation & Setup

### Prerequisites

- Java 21 or higher
- Maven 3.6+
- MySQL/PostgreSQL
- Your favorite IDE (IntelliJ IDEA, Eclipse, VS Code)

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/banking-system.git
cd banking-system
```

### 2. Configure Database

Edit `src/main/resources/application.properties`:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect

# SOAP Configuration
spring.ws.path=/ws
```

### 3. Build the Project

```bash
mvn clean install
```

### 4. Run the Application

```bash
mvn spring-boot:run
```

Or run from your IDE:
- Main class: `com.banking.core.BankingApplication`

The application will start on: `http://localhost:8085`

---

## 🔐 Authentication & Security

### JWT Authentication

UBank uses JWT (JSON Web Token) for stateless authentication with role-based access control.

#### Default Admin Credentials
```
Email: admin@ubank.com
Password: admin123
```

#### Authentication Flow

1. **Register** a new user (optional)
2. **Login** to get JWT token
3. **Use token** in Authorization header for protected endpoints

### API Endpoints

#### Public Endpoints (No Authentication Required)

##### Register New User
```bash
curl -X POST http://localhost:8085/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@ubank.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

##### Login
```bash
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@ubank.com",
    "password": "admin123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "admin@ubank.com",
  "role": "ADMIN"
}
```

#### Protected Endpoints (Requires Authentication)

##### Get Current User
```bash
curl -X GET http://localhost:8085/api/auth/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Security Features

✅ **JWT Authentication** - Stateless token-based auth  
✅ **BCrypt Password Encryption** - Industry-standard hashing  
✅ **Role-Based Access Control** - USER and ADMIN roles  
✅ **Method-Level Security** - @PreAuthorize annotations  
✅ **24-Hour Token Expiration** - Configurable lifetime  

### Access Control

| Endpoint | USER | ADMIN |
|----------|------|-------|
| POST /api/auth/register | ✅ Public | ✅ Public |
| POST /api/auth/login | ✅ Public | ✅ Public |
| GET /api/auth/me | ✅ | ✅ |
| GET /api/accounts/* | ✅ | ✅ |
| POST /api/accounts | ✅ | ✅ |
| GET /api/customers/{id} | ✅ | ✅ |
| POST /api/customers | ❌ | ✅ Admin Only |
| GET /api/customers | ❌ | ✅ Admin Only |

---

## 💼 Business Rules & Validation

### Transfer Limits

| Rule | Value | Enforcement |
|------|-------|-------------|
| Minimum Transfer | 1 TND | Per transaction |
| Maximum Single Transfer | 10,000 TND | Per transaction |
| Maximum Daily Transfer | 50,000 TND | Rolling 24 hours |
| Minimum Balance | 100 TND | After transaction |

### Account Status Rules

| Status | Can Transact? | Description |
|--------|---------------|-------------|
| **ACTIVE** | ✅ Yes | Normal operations allowed |
| **FROZEN** | ❌ No | Read-only, no transactions |
| **CLOSED** | ❌ No | Account permanently closed |

### Transfer Fees

**Same Bank Transfers**
- Fee: 10 TND flat fee
- Currency: Same as account

**Interbank Transfers**
- Same Currency: 10 TND
- Different Currency: 15 TND + 0.5% FX fee
- Minimum Fee: 5 TND

**Example:**
```
Transfer: 1000 EUR from TND account
FX Rate: TND/EUR = 0.30581
Converted: 3270 TND
FX Fee: 3270 × 0.5% = 16.35 TND
Base Fee: 15 TND
Total Fee: 31.35 TND
Total Deducted: 3301.35 TND
```

### Transaction Categories

- **DEPOSIT** - Money added to account
- **WITHDRAWAL** - Money removed from account
- **TRANSFER** - Money moved between accounts
- **FEE** - Service charges
- **INTEREST** - Interest payments
- **REFUND** - Refunded transactions

### Validation Chain

All transactions go through this validation:

1. ✅ Account status check (must be ACTIVE)
2. ✅ Transfer amount validation (min/max limits)
3. ✅ Sufficient balance check (including minimum balance)
4. ✅ Daily limit validation (rolling 24 hours)
5. ✅ FX conversion (if needed)
6. ✅ Fee calculation
7. ✅ Transaction execution

### Error Responses

| Error | HTTP Code | Description |
|-------|-----------|-------------|
| Account Frozen | 403 | Account is frozen |
| Account Closed | 403 | Account is closed |
| Insufficient Balance | 400 | Not enough funds |
| Below Minimum Balance | 400 | Would violate minimum balance |
| Transfer Too Small | 400 | Below 1 TND minimum |
| Transfer Too Large | 400 | Exceeds 10,000 TND limit |
| Daily Limit Exceeded | 400 | Exceeds 50,000 TND daily limit |

---

## 📖 API Documentation

### REST Endpoints

#### Base URL: `http://localhost:8085/api`

#### Accounts

```http
# Create Account
POST /accounts
Content-Type: application/json

{
  "customerId": 1,
  "iban": "TN5912345678901234567890",
  "balance": 1000.00,
  "currency": "TND"
}

# Get Account
GET /accounts/{iban}

# Update Account
PUT /accounts/{iban}

# Delete Account
DELETE /accounts/{iban}

# Get Customer Accounts
GET /accounts/customer/{customerId}
```

#### Customers

```http
# Create Customer
POST /customers
Content-Type: application/json

{
  "firstName": "Ahmed",
  "lastName": "Ben Salem",
  "email": "ahmed.bensalem@example.com",
  "phone": "+216 20 123 456",
  "address": "Tunis, Tunisia"
}

# Get Customer
GET /customers/{id}

# Update Customer
PUT /customers/{id}

# Delete Customer
DELETE /customers/{id}

# Find by Email
GET /customers/email/{email}
```

#### Cards

```http
# Create Card
POST /cards
Content-Type: application/json

{
  "accountId": 1,
  "cardNumber": "1234567890123456",
  "cardType": "DEBIT",
  "expiryDate": "2027-12-31",
  "cvv": "123"
}

# Get Card
GET /cards/{cardNumber}

# Get Cards by Account
GET /cards/account/{accountId}
```

#### Bank Branches

```http
# Create Branch
POST /branches
Content-Type: application/json

{
  "branchCode": "TUN001",
  "branchName": "Main Branch Tunis",
  "address": "Avenue Habib Bourguiba, Tunis",
  "phone": "+216 71 123 456"
}

# Get Branch
GET /branches/{branchCode}

# List All Branches
GET /branches
```

---

### SOAP Endpoints

#### WSDL URL
```
http://localhost:8085/ws/transactions.wsdl
```

#### Endpoint
```
http://localhost:8085/ws
```

#### Example Requests

##### Deposit Money

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" 
                  xmlns:soap="http://banking.com/core/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:depositRequest>
         <soap:iban>TN5912345678901234567890</soap:iban>
         <soap:amount>500.00</soap:amount>
      </soap:depositRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

##### Withdraw Money

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" 
                  xmlns:soap="http://banking.com/core/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:withdrawRequest>
         <soap:iban>TN5912345678901234567890</soap:iban>
         <soap:amount>200.00</soap:amount>
      </soap:withdrawRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

##### Transfer Money

```xml
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" 
                  xmlns:soap="http://banking.com/core/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:transferRequest>
         <soap:fromIban>TN5912345678901234567890</soap:fromIban>
         <soap:toIban>TN5998765432109876543210</soap:toIban>
         <soap:amount>300.00</soap:amount>
      </soap:transferRequest>
   </soapenv:Body>
</soapenv:Envelope>
```

---

## 🧪 Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test

```bash
mvn test -Dtest=AccountServiceTest
```

### Test Coverage

The project includes unit tests for:
- Service layer (business logic)
- Repository layer (data access)
- Controller layer (REST endpoints)
- SOAP endpoints

### Manual Testing

#### Using cURL (REST)

```bash
# Login first to get token
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@ubank.com","password":"admin123"}'

# Create account (use token from login response)
curl -X POST http://localhost:8085/api/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"customerId":1,"iban":"TN5912345678901234567890","balance":1000.00,"currency":"TND"}'

# Get account
curl http://localhost:8085/api/accounts/TN5912345678901234567890 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Using SoapUI or Postman (SOAP)

1. Import WSDL: `http://localhost:8085/ws/transactions.wsdl`
2. Create requests from the imported operations
3. Execute deposit/withdraw/transfer operations

---

## 🎯 Design Decisions

### Why REST for CRUD?

- **Simplicity**: Easy to implement and consume
- **Stateless**: No session management needed
- **JSON**: Lightweight, human-readable format
- **Modern**: Best fit for web/mobile applications
- **Cacheable**: HTTP caching mechanisms

### Why SOAP for Transactions?

- **Security**: WS-Security standards for banking operations
- **Atomicity**: Built-in transaction support
- **Contract-first**: WSDL provides strict contract
- **Legacy compatibility**: Integrates with old banking systems (ERP, core banking)
- **Reliability**: Message-level reliability and error handling
- **Audit trail**: XML messages are easily logged and tracked

### Shared Service Layer

```
REST Controllers  ────┐
                      ├──→  Service Layer  ───→  Repository  ───→  Database
SOAP Endpoints   ─────┘
```

**Benefits:**
- **DRY Principle**: No code duplication
- **Single source of truth**: Business logic in one place
- **Easy maintenance**: Changes apply to both APIs
- **Consistent behavior**: Same validation and processing
- **Easier testing**: Test once, valid for both interfaces

### Transaction Management

All financial operations use `@Transactional` annotation to ensure:
- **Atomicity**: All-or-nothing execution
- **Consistency**: Database remains in valid state
- **Isolation**: Concurrent transactions don't interfere
- **Durability**: Committed changes are permanent

---

## 📊 Database Schema

```sql
Customer (1) ──< (N) Account (1) ──< (N) Card
                        │
                        └──< (N) Transaction
                        
BankBranch (1) ──< (N) Account
```

---

## 🔒 Security Considerations

### Implemented
- Input validation
- Transaction atomicity
- Error handling

### Recommended Additions
- Spring Security (JWT/OAuth2)
- Rate limiting
- SSL/TLS encryption
- WS-Security for SOAP
- Database encryption
- Audit logging

---

## 🚦 Future Enhancements

- [ ] Add authentication & authorization
- [ ] Implement rate limiting
- [ ] Add API versioning
- [ ] Create Swagger/OpenAPI documentation
- [ ] Add pagination for list endpoints
- [ ] Implement caching (Redis)
- [ ] Add monitoring (Prometheus, Grafana)
- [ ] Implement message queues (RabbitMQ/Kafka)
- [ ] Add Docker support
- [ ] CI/CD pipeline
- [ ] Add more transaction types (loan, interest calculation)

---

## 👥 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request


---

## 📧 Contact

Oussama Zribi - oussama2101@gmail.com

Project Link: [https://github.com/zoussama/UBank](https://github.com/zoussama/UBank)

---

## 🙏 Acknowledgments

- Spring Boot Documentation
- SOAP Web Services Best Practices
- RESTful API Design Guidelines
- Banking System Architecture Patterns

---

**Made with ❤️ for educational purposes**
### 💳 Card Management
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/v1/cards/apply` | Apply for a new card | USER |
| POST | `/api/v1/cards/{id}/activate` | Activate a card | USER |
| POST | `/api/v1/cards/{id}/freeze` | Freeze a card | USER |
| PUT | `/api/v1/cards/{id}/limits` | Update card limits | USER |
| GET | `/api/v1/cards/my-cards` | View my cards | USER |
| GET | `/api/v1/admin/cards` | View all cards | ADMIN |

#### Card Types
1. **DEBIT_CLASSIC**: Standard debit card
2. **DEBIT_PREMIUM**: High limits, premium benefits
3. **CREDIT_CLASSIC**: Standard credit card
4. **CREDIT_PREMIUM**: High credit limit
5. **VIRTUAL**: Online use only
6. **PREPAID**: Reloadable card

---

## 🔄 Cards, Margin & Profit Engine Flow

```mermaid
graph TD
    %% Actors & Inputs
    User((User))
    Merch[Merchant/POS]
    ATM[ATM Network]
    Online[Online Gateway]

    %% Card Types
    subgraph Cards ["💳 Card Ecosystem"]
        Debit[Debit Card]
        Credit[Credit Card]
        Virtual[Virtual Card]
        Prepaid[Prepaid Card]
    end

    %% Transaction Processing
    subgraph TxProc ["⚙️ Transaction Processing"]
        TxSwitch[Transaction Switch]
        RiskEngine{Risk & Fraud Check}
        LimitCheck{Limit Check}
        GeoCheck{Country/Geo Check}
    end

    %% Profit & Margin Engine
    subgraph ProfitEngine ["💰 Profit & Margin Engine"]
        FeeCalc[Fee Calculator]
        FXMargin[FX Margin Calculator]
        Interchange[Interchange Fee Logic]
        InterestCalc[Credit Interest Calculator]
        RevenueLedger[(Revenue Ledger)]
    end

    %% Compliance & Rules
    subgraph Rules ["📜 Compliance & Country Rules"]
        TN_Rules[Tunisia Rules]
        FR_Rules[France Rules]
        MA_Rules[Morocco Rules]
    end

    %% Output
    subgraph Outputs ["📢 Outputs"]
        Notify[Notification Service]
        Statement[Statement Generation]
        GL[General Ledger]
    end

    %% Flows
    User -->|Uses| Debit
    User -->|Uses| Credit
    User -->|Uses| Virtual
    User -->|Uses| Prepaid

    Debit --> TxSwitch
    Credit --> TxSwitch
    Virtual --> TxSwitch
    Prepaid --> TxSwitch

    TxSwitch --> GeoCheck
    GeoCheck -->|Tunisia| TN_Rules
    GeoCheck -->|France| FR_Rules
    GeoCheck -->|Morocco| MA_Rules
    
    TN_Rules --> RiskEngine
    FR_Rules --> RiskEngine
    MA_Rules --> RiskEngine

    RiskEngine -->|Approved| LimitCheck
    RiskEngine -->|Rejected| Notify

    LimitCheck -->|Pass| FeeCalc
    LimitCheck -->|Fail| Notify

    %% Fee & Margin Logic
    FeeCalc -->|ATM/POS Fee| RevenueLedger
    FeeCalc --> FXMargin
    FXMargin -->|Cross-Border Spread| RevenueLedger
    FeeCalc --> Interchange
    Interchange -->|Merchant Commission| RevenueLedger
    
    %% Credit Specific
    Credit --> InterestCalc
    InterestCalc -->|Revolving Interest| RevenueLedger

    %% Finalization
    RevenueLedger --> GL
    RevenueLedger --> Notify
    RevenueLedger --> Statement

    %% Notifications
    Notify -->|SMS/Push| User
```

### 💰 Savings & Deposits
| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/v1/savings/create` | Open new savings account | USER |
| POST | `/api/v1/savings/{id}/deposit` | Deposit funds | USER |
| POST | `/api/v1/savings/{id}/withdraw` | Withdraw funds | USER |
| GET | `/api/v1/savings/{id}` | Get account details | USER |
| GET | `/api/v1/savings/{id}/transactions` | Get transaction history | USER |
| GET | `/api/v1/savings/{id}/simulate-interest` | Simulate interest earnings | USER |
| POST | `/api/v1/savings/{id}/close` | Close account | USER |
| GET | `/api/v1/admin/savings/accounts` | View all savings accounts | ADMIN |
| POST | `/api/v1/admin/savings/interest/post` | Trigger monthly interest posting | ADMIN |

#### Account Types
1. **SAVINGS**: Standard savings (3.5%)
2. **FIXED_TERM**: High interest (6.0%), penalty on early withdrawal
3. **CHILDREN**: For minors (3.5%)
4. **PREMIUM**: High balance required (5.5%)
5. **MULTI_CURRENCY**: Foreign currency accounts (4.0%)

---

### 🏦 Loan Management API (Sprint 14)

### Public Endpoints (No Auth)
- POST /api/v1/public/loans/simulate - Loan calculator
- GET /api/v1/public/loans/info - Loan types info

### Customer Endpoints  
- POST /api/v1/loans/apply - Apply for loan
- GET /api/v1/loans/my-loans - View loans
- POST /api/v1/loans/{id}/repay - Make payment

### Admin Endpoints
- GET /api/v1/admin/loans/pending - Pending applications
- POST /api/v1/admin/loans/process/{id} - Approve/reject

### Loan Types: CONSUMER, AUTO, BUSINESS, MORTGAGE, CONSTRUCTION, EDUCATION, DEBT_CONSOLIDATION
### Rates: 4-14% (risk-adjusted)

---

### 📈 Investment Portfolio API (Sprint 16 — Stocks, Crypto, Bonds)

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| POST | `/api/v1/investments/portfolios` | Create investment portfolio linked to funding account | USER, CUSTOMER |
| GET | `/api/v1/investments/portfolios/my` | List authenticated customer portfolios | USER, CUSTOMER |
| GET | `/api/v1/investments/portfolios/{portfolioId}` | Portfolio valuation, PnL & annual bond yield summary | USER, CUSTOMER |
| POST | `/api/v1/investments/portfolios/{portfolioId}/buy` | Buy `STOCK`, `CRYPTO`, or `BOND` | USER, CUSTOMER |
| POST | `/api/v1/investments/portfolios/{portfolioId}/sell` | Sell `STOCK`, `CRYPTO`, or `BOND` | USER, CUSTOMER |
| GET | `/api/v1/investments/portfolios/{portfolioId}/orders` | View order execution history | USER, CUSTOMER |

#### Security Note (CSRF)
- `SecurityConfig` uses strictly stateless JWT authentication (`SessionCreationPolicy.STATELESS`) via the `Authorization: Bearer` header (`JwtAuthenticationFilter`), with no session or authentication cookies, making CSRF disabling safe and documented.
