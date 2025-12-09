
Banking System Simulator – Microservices Architecture

This project is a Microservices-based Banking System built using Spring Boot, Spring Cloud, and MongoDB.
It is designed to demonstrate how a banking application can be modularized into independent, scalable, and fault-tolerant services.
Each service performs a specific role and communicates with others via REST APIs through an API Gateway.

<img width="459" height="319" alt="image" src="https://github.com/user-attachments/assets/4fba0ffc-21ff-40ad-a9b9-bd5607060d55" />

1. Account Service
Description

Handles all account-related operations such as creating accounts, retrieving details, updating balances, and activating/deactivating accounts.
| Method | Endpoint                                | Description              |
| ------ | --------------------------------------- | ------------------------ |
| POST   | `/api/accounts`                         | Create a new account     |
| GET    | `/api/accounts/{accountNumber}`         | Retrieve account details |
| PUT    | `/api/accounts/{accountNumber}/balance` | Update account balance   |
| PUT    | `/api/accounts/{accountNumber}/status`  | Change account status    |



2. Transaction Service
Description

Processes deposits, withdrawals, and transfers between accounts.
Communicates with: Account Service (to update balances)

| Method | Endpoint                                    | Description                    |
| ------ | ------------------------------------------- | ------------------------------ |
| POST   | `/api/transactions/deposit`                 | Deposit amount                 |
| POST   | `/api/transactions/withdraw`                | Withdraw amount                |
| POST   | `/api/transactions/transfer`                | Transfer between accounts      |
| GET    | `/api/transactions/account/{accountNumber}` | Get transactions of an account |



3. Notification Service
Description

Logs or simulates notifications for transaction events.

API Endpoints
| Method | Endpoint                  | Description                |
| ------ | ------------------------- | -------------------------- |
| POST   | `/api/notifications/send` | Send or log a notification |

4. Supporting Services
Eureka Server

Service registry where all microservices register themselves.
Used for dynamic service discovery.

API Gateway

Entry point for all external requests.
Routes incoming calls to the appropriate microservice.

Route Mapping:

| Route Pattern           | Service              |
| ----------------------- | -------------------- |
| `/api/accounts/**`      | Account Service      |
| `/api/transactions/**`  | Transaction Service  |
| `/api/notifications/**` | Notification Service |



after testing in the postman ,we got all endpoints correctly
![WhatsApp Image 2025-12-09 at 18 11 24_c77562f0](https://github.com/user-attachments/assets/f9bd4d6c-3d3b-43cd-9e55-10697b5c923a)
