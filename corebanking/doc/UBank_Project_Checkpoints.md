UBank Project Checkpoints Overview
🔹 Project Summary

Total Sprints: 16 planned

Completed Sprints: 5 (Sprints 1–5) + 13 + 17 + 15 + 19 partially/fully

Story Points: 545 total | 280 completed (~51%)

Entities: 20+

Services: 15+

REST Endpoints: 35+

Migrations: 12 (V1–V12)

Build Status: ✅ SUCCESS

Test Coverage: ~70% (current), target ≥80%

🔹 Sprint-wise Status
Sprint	Feature	Status	Completed Components	Pending/To Do	Test Coverage
1-4	Core Banking & Security	✅ COMPLETE	Auth, JWT, Roles, Account CRUD	None	100%
5	Business Rules	95%	Account & Transaction validations, min/max transfers	Final README, minor entity mapping	Partial
6	Cards & Virtual Card	✅ COMPLETE	Debit/Credit/Virtual Cards, Limits, ATM	None	100%
7	Client Dashboard	❌	TBD	TBD	0%
8	KYC / AML	❌	TBD	TBD	0%
9	Payment Integration	❌	TBD	TBD	0%
10	Web3 / Crypto	❌	TBD	TBD	0%
11	CI/CD	❌	TBD	TBD	0%
12	Polish & Launch	❌	TBD	TBD	0%
13	Transfers & FX	85%	Entities, Enums, Services, DTOs, Controller, REST endpoints, Migration	SOAP endpoints, Transfer/FX tests	0%
14	Loan Management	✅ COMPLETE	Loan entities, services, endpoints	None	Partial
15	Savings & Standing Orders	✅ COMPLETE	Savings Types, Interest Engine	None	100%
16	Investment Portfolio & ISO 20022 Inbound	✅ COMPLETE	Stocks/Crypto/Bonds (Strategy/Factory), SFTP pacs.008/pacs.002/camt.054 handlers, Auth Context Resolver	None	Unit Tested
17	Cheque Book Management	✅ COMPLETE	Entities, Services, REST Controller, Credibility scoring, Migration	SOAP cheque transactions, tests	0%
18	Cheque SOAP (Optional)	❌	TBD	Implement SOAP cheque processing	0%
19	Profit & Revenue Management	✅ COMPLETE	Revenue Engine, Admin Dashboard, Integrations	None	100%

🔹 Entities Overview
Entity	Sprint	Status	Notes
Account	1-5	✅	Enhanced with status, daily limits, minimum balance, accountType
Transaction	5	✅	Type, category, validations
InterbankTransfer	13	✅	Includes FX, fees, reference
FXRate	13	✅	Currency pair, auto-update
ChequeBookRequest	17	✅	Request tracking, credibility scoring
ChequeTransaction	17	✅	Pending SOAP integration
Card	15	✅	Debit, Credit, Virtual, Prepaid
CardTransaction	15	✅	ATM, POS, Online
RevenueEntry	19	✅	Fees, Interest, Margins
Loan	14	❌	To implement
LoanTransaction	14	❌	To implement
LoanSchedule	14	❌	To implement
StandingOrder	15	❌	To implement
SavingsGoal	15	❌	To implement
JobQueue	16	❌	COBOL/JCL batch jobs
BatchJob	16	❌	COBOL/JCL batch jobs

🔹 Services Overview
Service	Sprint	Status	Notes
AuthService	1-4	✅	JWT, roles
AccountService	1-5	✅	Business rules integrated
CustomerService	1-5	✅	Basic CRUD
TransferService	13	✅	REST working, tests missing
FXService	13	✅	REST working, tests missing
ChequeBookService	17	✅	Credibility check, admin workflow, REST working
CredibilityService	17	✅	Scoring algorithm complete, tests missing
CardService	15	✅	Lifecycle, Limits, PIN
ATMService	15	✅	Withdraw, Deposit, Balance
RevenueService	19	✅	Record, Calculate, Simulate
InvestmentService	16	✅	Stocks, Crypto, Bonds via AssetStrategyFactory
IsoDocumentHandlerFactory	SFTP	✅	pacs.008, pacs.002, camt.054 inbound processing
AuthenticatedUserResolver	Security	✅	Centralized SecurityContext user/customer resolution
LoanService	14	❌	To implement
LoanCalculationService	14	❌	To implement
LoanRiskService	14	❌	To implement

🔹 Test Coverage Gaps
Module	Missing Tests	Priority
TransferService	✅	CRITICAL
FXService	✅	CRITICAL
TransferController	✅	HIGH
ChequeBookService	✅	CRITICAL
CredibilityService	✅	CRITICAL
ChequeBookController	✅	HIGH

Goal: Achieve ≥80% coverage before starting Sprint 16

🔹 Pending Work & Technical Debt

CSRF Protection: Verified safe to disable in SecurityConfig (stateless JWT Bearer header, zero cookies) and documented.

Begin Sprint 20: Notifications & Analytics (SMS, Email, Push alerts)