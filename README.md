# Online Banking System (Spring Boot)
A complete Online Banking Demo Application built using Spring Boot, providing core banking features such as customer management, account handling, deposit/withdraw, fund transfer, and transaction history — all with a simple HTML + JavaScript frontend.

## Features
### Customer Management
- Add new customer
- Edit customer details
- Delete customer
- View list of customers
### Account Management
- Create bank account for a customer (SAVINGS / CURRENT)
- View all accounts with balances
### Transactions
- Deposit money
- Withdraw money (insufficient balance validation)
- Transfer funds between accounts
- View transaction history
### Frontend UI
- Plain HTML + JavaScript (Fetch API)
- Served from Spring Boot static resources

## Tech Stack
| Component | Technology |
|----------|------------|
| Backend | Spring Boot |
| Language | Java |
| Database | MySQL / H2 |
| ORM | Spring Data JPA |
| Build Tool | Maven |
| Frontend | HTML, CSS, JavaScript |

## Project Structure
src/main/java/com/girija/user/service
│
├── controller
│   ├── HomeController.java
│   ├── CustomerController.java
│   └── AccountController.java
│
├── entity
│   ├── Customer.java
│   ├── Account.java
│   └── Transaction.java
│
├── repository
│   ├── CustomerRepository.java
│   ├── AccountRepository.java
│   └── TransactionRepository.java
│
└── UserServiceApplication.java
src/main/resources
├── application.properties
└── static/index.html

## Database Configuration (application.properties example)
spring.datasource.url=jdbc:mysql://localhost:3306/online_banking
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

## How to Run
mvn spring-boot:run
Open in browser:
http://localhost:8080/

## REST API Endpoints
### Customers
GET /api/customers
POST /api/customers
PUT /api/customers/{id}
DELETE /api/customers/{id}
### Accounts
GET /api/accounts
POST /api/accounts
GET /api/accounts/{id}
POST /api/accounts/{id}/deposit
POST /api/accounts/{id}/withdraw
GET /api/accounts/{id}/transactions
POST /api/accounts/transfer

## Demo Flow
1. Add a customer
2. Create an account using customer ID
3. Load accounts and view balances
4. Deposit / Withdraw / Transfer funds
5. Check transaction history

## Future Enhancements
- Spring Security + JWT Authentication
- React / Bootstrap advanced UI
- Service layer architecture
- Export transactions to PDF / Excel

## Author
Girija Singhal  



