# SLU Finder - Backend API

## Project Overview

SLU Finder is a student networking application developed for Saint Louis University. The main purpose of this application is to help students find other students with similar interests, make connections and communicate through messages.

This project was developed as part of CSCI 5360 - Web Technologies, Fall 2026.

**Developer:** Abishek Arivudainambi  
**University:** Saint Louis University  
**Course:** CSCI 5360 - Web Technologies

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | REST API development |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| MySQL | Database |
| Hibernate / JPA | Database operations |
| Maven | Dependency management |
| Gmail SMTP | Email OTP verification |
| React Native / Expo | Frontend application |
| Python | Matching algorithm and performance evaluation |

## Main Features

- Student registration with email OTP verification
- Secure login using JWT
- Student profile management
- Interest selection and management
- Student discovery using Weighted Jaccard similarity
- Match percentage calculation
- Friend request management
- Private messaging between connected students
- Duplicate message prevention using UUID
- Profile visibility management
- Block and unblock students
- Report inappropriate users
- Account deletion

## System Architecture

The backend follows a layered architecture to separate API requests, business logic and database operations.

```text
React Native / Expo Frontend
              |
          REST API
              |
       Spring Security
       JWT Authentication
              |
          Controller
              |
        Service Layer
              |
          DAO Layer
              |
         Repository
              |
        MySQL Database
```

## Project Structure

```text
slu_finder_api/
├── database/
│   ├── schema.sql
│   └── seed.sql
├── src/
│   ├── main/
│   │   ├── java/com/app/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dao/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── util/
│   │   └── resources/
│   └── test/
├── pom.xml
├── .gitignore
└── README.md
```

## Database Setup

Create a new MySQL database:

```sql
CREATE DATABASE slu_finder_local
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;
```

Import the database schema:

```bash
mysql -u root -p slu_finder_local < database/schema.sql
```

Import the initial roles and interests:

```bash
mysql -u root -p slu_finder_local < database/seed.sql
```

The database contains 14 tables. UUID is used as the primary key for the main student-related entities.

## Backend Setup

### Prerequisites

- Compatible Java JDK
- Maven
- MySQL 8
- Eclipse, IntelliJ IDEA or VS Code
- Gmail SMTP credentials for OTP verification

### Clone the Repository

```bash
git clone https://github.com/Abishek-SLU/slu_finder_api.git

cd slu_finder_api
```

### Configure the Application

Configure the local application properties with your