# Finance Data Processing and Access Control Backend

A production-ready Spring Boot backend for a finance dashboard system with role-based access control, financial record management, and analytics APIs.

---

## Tech Stack

| Layer        | Technology                    |
|-------------|-------------------------------|
| Language     | Java 17                       |
| Framework    | Spring Boot 3.2               |
| Database     | SQLite (via Hibernate)        |
| Auth         | JWT (jjwt 0.12)               |
| Validation   | Jakarta Bean Validation       |
| Build        | Maven                         |
| Testing      | JUnit 5 + Mockito             |

---

## Project Structure

```
src/main/java/com/zorvyn/finance/
├── config/           # Security config, data seeder
├── controller/       # REST controllers (Auth, User, Records, Dashboard)
├── dto/              # Request/Response DTOs
├── entity/           # JPA entities (User, FinancialRecord)
├── enums/            # Role, TransactionType
├── exception/        # Custom exceptions + global handler
├── repository/       # Spring Data JPA repositories
├── security/         # JWT filter, JwtUtil, UserDetailsService
└── service/          # Business logic (Auth, User, Record, Dashboard)
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run the Application

```bash
# Clone the repository
git clone <repo-url>
cd finance-backend

# Build and run
mvn spring-boot:run
```

The server starts at `http://localhost:8080`.
SQLite database file `finance.db` is created automatically in the project root.

### Default Admin Account

On first startup, a default admin is seeded:

| Field    | Value      |
|----------|------------|
| username | `admin`    |
| password | `admin123` |
| role     | `ADMIN`    |

---

## Authentication

All protected endpoints require a Bearer token in the `Authorization` header:

```
Authorization: Bearer <your_jwt_token>
```

Tokens are obtained via `/api/auth/login`.

---

## API Reference

### Auth

| Method | Endpoint            | Access  | Description         |
|--------|---------------------|---------|---------------------|
| POST   | `/api/auth/login`   | Public  | Login, get JWT      |
| POST   | `/api/auth/register`| Public  | Register new user   |

#### POST /api/auth/login
```json
{
  "username": "admin",
  "password": "admin123"
}
```
**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJ...",
    "username": "admin",
    "role": "ADMIN"
  }
}
```

#### POST /api/auth/register
```json
{
  "username": "analyst1",
  "email": "analyst1@example.com",
  "password": "securepass",
  "role": "ANALYST"
}
```
> `role` is optional — defaults to `VIEWER` if omitted.

---

### Users (ADMIN only)

| Method | Endpoint         | Description             |
|--------|------------------|-------------------------|
| GET    | `/api/users`     | List all users          |
| GET    | `/api/users/{id}`| Get user by ID          |
| POST   | `/api/users`     | Create user             |
| PUT    | `/api/users/{id}`| Update user             |
| DELETE | `/api/users/{id}`| Deactivate user (soft)  |

#### POST /api/users
```json
{
  "username": "viewer1",
  "email": "viewer1@example.com",
  "password": "pass123",
  "role": "VIEWER"
}
```

#### PUT /api/users/{id}
```json
{
  "role": "ANALYST",
  "active": true
}
```
> All fields are optional. Only provided fields are updated.

---

### Financial Records

| Method | Endpoint            | Access                     | Description                 |
|--------|---------------------|----------------------------|-----------------------------|
| GET    | `/api/records`      | VIEWER, ANALYST, ADMIN     | List records (with filters) |
| GET    | `/api/records/{id}` | VIEWER, ANALYST, ADMIN     | Get record by ID            |
| POST   | `/api/records`      | ADMIN only                 | Create record               |
| PUT    | `/api/records/{id}` | ADMIN only                 | Update record               |
| DELETE | `/api/records/{id}` | ADMIN only                 | Soft delete record          |

#### GET /api/records — Query Parameters

| Param    | Type   | Example       | Description              |
|----------|--------|---------------|--------------------------|
| type     | string | `INCOME`      | Filter by type           |
| category | string | `Salary`      | Filter by category       |
| from     | date   | `2024-01-01`  | Filter from date         |
| to       | date   | `2024-12-31`  | Filter to date           |
| page     | int    | `0`           | Page number (default: 0) |
| size     | int    | `20`          | Page size (default: 20)  |

**Example:** `GET /api/records?type=EXPENSE&category=Rent&from=2024-01-01`

#### POST /api/records
```json
{
  "amount": 75000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-06-01",
  "notes": "June salary"
}
```

#### PUT /api/records/{id}
```json
{
  "amount": 80000.00,
  "notes": "Updated salary"
}
```
> All fields are optional. Only provided fields are updated.

---

### Dashboard

| Method | Endpoint                  | Access                  | Description       |
|--------|---------------------------|-------------------------|-------------------|
| GET    | `/api/dashboard/summary`  | VIEWER, ANALYST, ADMIN  | Full summary data |

#### Response structure:
```json
{
  "success": true,
  "data": {
    "totalIncome": 150000.00,
    "totalExpenses": 45000.00,
    "netBalance": 105000.00,
    "categoryBreakdown": [
      { "category": "Salary", "type": "INCOME", "total": 150000.00 },
      { "category": "Rent",   "type": "EXPENSE", "total": 25000.00 }
    ],
    "monthlyTrends": [
      { "month": "2024-06", "type": "INCOME",  "total": 75000.00 },
      { "month": "2024-06", "type": "EXPENSE", "total": 22000.00 }
    ],
    "recentActivity": [ ... ]
  }
}
```

---

## Role Permissions Matrix

| Action                      | VIEWER | ANALYST | ADMIN |
|-----------------------------|--------|---------|-------|
| View dashboard summary      | ✅     | ✅      | ✅    |
| View records (list/detail)  | ✅     | ✅      | ✅    |
| Create financial records    | ❌     | ❌      | ✅    |
| Update financial records    | ❌     | ❌      | ✅    |
| Delete financial records    | ❌     | ❌      | ✅    |
| Manage users                | ❌     | ❌      | ✅    |

---

## Error Handling

All errors follow a consistent response format:

```json
{
  "success": false,
  "message": "Descriptive error message",
  "data": null
}
```

Validation errors include field-level detail:

```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "amount": "Amount must be greater than 0",
    "category": "Category is required"
  }
}
```

| HTTP Status | When                                    |
|-------------|----------------------------------------|
| 200         | Success                                 |
| 201         | Resource created                        |
| 400         | Validation error / bad input            |
| 401         | Unauthenticated / invalid token         |
| 403         | Insufficient role permissions           |
| 404         | Resource not found                      |
| 500         | Unexpected server error                 |

---

## Running Tests

```bash
mvn test
```

Tests cover:
- Auth service: login, register, role assignment, duplicate checks
- Record service: CRUD, soft delete, access via security context

---

## Design Decisions & Assumptions

1. **SQLite** was chosen for zero-setup portability. The database file (`finance.db`) is created automatically. For production, swap to PostgreSQL by changing the datasource properties.

2. **Soft deletes** are used for both users (deactivation) and financial records (`deleted` flag). This preserves audit history without data loss.

3. **Role model**: Three roles (VIEWER, ANALYST, ADMIN) are enforced at both the security config level (URL-based) and the service layer. ANALYST has the same read permissions as VIEWER in this implementation — the distinction is preserved in the role model for future write-specific analytics endpoints.

4. **JWT expiry** is set to 24 hours. Tokens are stateless; logout is handled client-side by discarding the token.

5. **Pagination** is enabled on record listing (`page`, `size` query params) to avoid large payloads.

6. **Input trimming** is applied to category fields to avoid duplicate categories due to whitespace.

7. **Default user**: An admin user is seeded automatically on first boot. In production this should be replaced with a secure onboarding flow.

---

## Sample cURL Requests

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Create a record (replace TOKEN)
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount":50000,"type":"INCOME","category":"Salary","date":"2024-06-01"}'

# Dashboard summary
curl http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Bearer TOKEN"

# Filter records
curl "http://localhost:8080/api/records?type=EXPENSE&from=2024-01-01&page=0&size=10" \
  -H "Authorization: Bearer TOKEN"
```
