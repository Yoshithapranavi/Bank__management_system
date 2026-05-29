# Bank Management System

A real-world banking application built with Spring Boot, Java 17 LTS, MySQL, Spring Security, JWT, and Bootstrap 5.

## Stack

- Frontend: HTML5, CSS3, JavaScript, Bootstrap 5
- Backend: Java 17 LTS, Spring Boot, Spring MVC, Spring Data JPA, Hibernate
- Database: MySQL
- Security: Spring Security, BCrypt, JWT
- Build: Maven

## Core Features

- Register and login with JWT authentication
- View and update customer profile
- Create accounts and check balances
- Deposit, withdraw, and transfer funds
- View transaction history and mini statements
- Admin dashboard for customers, accounts, and transactions

## Project Layout

- `src/main/java/com/bankmanagementsystem/controller` - REST controllers
- `src/main/java/com/bankmanagementsystem/service` - service contracts
- `src/main/java/com/bankmanagementsystem/service/impl` - business logic
- `src/main/java/com/bankmanagementsystem/repository` - JPA repositories
- `src/main/java/com/bankmanagementsystem/entity` - persistence entities
- `src/main/java/com/bankmanagementsystem/dto` - request and response objects
- `src/main/java/com/bankmanagementsystem/security` - JWT and Spring Security setup
- `src/main/java/com/bankmanagementsystem/exception` - custom exceptions and global handler
- `src/main/resources/static` - Bootstrap pages and client-side JavaScript

## Default Admin

The app seeds a default admin on startup if one does not exist.

- Email: `admin@bank.local`
- Password: `Admin@1234`

## Configuration

Update `src/main/resources/application.properties` before running locally:

- `spring.datasource.url`
- `spring.datasource.username`
- `spring.datasource.password`
- `app.jwt.secret`

## Run

From the project root on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The app runs locally on `http://localhost:8081/` because `8080` is occupied on this machine.

Or compile first:

```powershell
.\mvnw.cmd -DskipTests compile
```

## Frontend Pages

- `/` - landing page
- `/login.html` - login page
- `/register.html` - registration page
- `/dashboard.html` - customer dashboard
- `/admin.html` - admin dashboard

## Key REST APIs

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/customer/profile`
- `PUT /api/customer/update`
- `POST /api/account/create`
- `GET /api/account/{accountNo}`
- `POST /api/transaction/deposit`
- `POST /api/transaction/withdraw`
- `POST /api/transaction/transfer`
- `GET /api/transaction/history/{accountNo}`
- `GET /api/admin/customers`
- `GET /api/admin/accounts`
- `GET /api/admin/transactions`

## Postman Notes

- Send the JWT token in the `Authorization` header as `Bearer <token>`
- Use the customer login response token for protected customer APIs
- Use the admin login token for admin endpoints
