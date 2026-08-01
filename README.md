# Smart Expense Tracker API

A REST API built with **Java 17 + Spring Boot 3** to manage daily personal expenses —
add, view, filter by category, calculate totals, and delete entries. Data is persisted
to a local JSON file (`data/expenses.json`), so records survive app restarts without
needing a database.

---

## Features

| # | Feature | Endpoint |
|---|---------|----------|
| 1 | Add Expense | `POST /api/expenses` |
| 2 | View All Expenses | `GET /api/expenses` |
| 3 | Filter by Category | `GET /api/expenses?category=Food` |
| 4 | Calculate Total (overall or per category) | `GET /api/expenses/total` |
| 5 | Get One Expense | `GET /api/expenses/{id}` |
| 6 | Delete Expense | `DELETE /api/expenses/{id}` |

---

## Tech Stack

- Java 17
- Spring Boot 3.3.4 (Web, Validation)
- Jackson (JSON serialization + JSR-310 for `LocalDate`)
- JSON file storage (no external DB required)
- JUnit 5 + MockMvc for tests
- Maven

---

## Project Structure

```
expense-tracker/
├── pom.xml
├── README.md
├── .gitignore
├── data/
│   └── expenses.json                  # acts as the "database"
└── src/
    ├── main/
    │   ├── java/com/expensetracker/
    │   │   ├── ExpenseTrackerApplication.java
    │   │   ├── model/
    │   │   │   └── Expense.java
    │   │   ├── repository/
    │   │   │   └── ExpenseRepository.java   # reads/writes expenses.json
    │   │   ├── service/
    │   │   │   └── ExpenseService.java      # business logic
    │   │   ├── controller/
    │   │   │   └── ExpenseController.java   # REST endpoints
    │   │   ├── dto/
    │   │   │   └── TotalExpenseResponse.java
    │   │   └── exception/
    │   │       ├── ExpenseNotFoundException.java
    │   │       ├── ErrorResponse.java
    │   │       └── GlobalExceptionHandler.java
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/expensetracker/
            └── ExpenseControllerTest.java
```

---

## How to Run

### Prerequisites
- Java 17+
- Maven 3.6+

### Steps

```bash
# 1. Unzip / open the project folder
cd expense-tracker

# 2. Run the app
mvn spring-boot:run
```

The API will start at: `http://localhost:8080`

To run tests:
```bash
mvn test
```

To build a runnable jar:
```bash
mvn clean package
java -jar target/smart-expense-tracker-1.0.0.jar
```

---

## API Documentation & Examples

### 1. Add an Expense
`POST /api/expenses`

Request body:
```json
{
  "title": "Pizza",
  "amount": 300,
  "category": "Food",
  "date": "2026-07-31"
}
```

Response `201 Created`:
```json
{
  "id": 1,
  "title": "Pizza",
  "amount": 300.0,
  "category": "Food",
  "date": "2026-07-31"
}
```

curl:
```bash
curl -X POST http://localhost:8080/api/expenses \
  -H "Content-Type: application/json" \
  -d '{"title":"Pizza","amount":300,"category":"Food","date":"2026-07-31"}'
```

Validation errors (`400 Bad Request`) — e.g. blank title or amount ≤ 0:
```json
{
  "timestamp": "2026-07-31 10:15:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "One or more fields are invalid",
  "validationErrors": {
    "title": "Title must not be empty",
    "amount": "Amount must be greater than 0"
  }
}
```

---

### 2. View All Expenses
`GET /api/expenses`

```bash
curl http://localhost:8080/api/expenses
```

---

### 3. Filter by Category
`GET /api/expenses?category=Food`

```bash
curl "http://localhost:8080/api/expenses?category=Food"
```
(Category match is case-insensitive.)

---

### 4. Calculate Total

Overall total:
```bash
curl http://localhost:8080/api/expenses/total
```
```json
{ "category": "ALL", "total": 1600.0, "count": 3 }
```

Total for a specific category:
```bash
curl "http://localhost:8080/api/expenses/total?category=Food"
```
```json
{ "category": "Food", "total": 300.0, "count": 1 }
```

---

### 5. Get a Single Expense
`GET /api/expenses/{id}`
```bash
curl http://localhost:8080/api/expenses/1
```
Returns `404 Not Found` with an error body if the id doesn't exist.

---

### 6. Delete an Expense
`DELETE /api/expenses/{id}`
```bash
curl -X DELETE http://localhost:8080/api/expenses/1
```
Returns `204 No Content` on success, `404 Not Found` if the id doesn't exist.

---

## Validation Rules

| Field | Rule |
|---|---|
| `title` | required, not blank |
| `amount` | required, must be > 0 |
| `category` | required, not blank |
| `date` | required, format `yyyy-MM-dd` |

## Error Handling

All errors return a consistent JSON shape via a global exception handler:
```json
{
  "timestamp": "2026-07-31 10:15:00",
  "status": 404,
  "error": "Not Found",
  "message": "Expense not found with id: 99"
}
```

Handled cases:
- `400` — validation failures (`MethodArgumentNotValidException`)
- `400` — bad request params (`IllegalArgumentException`)
- `404` — expense not found (`ExpenseNotFoundException`)
- `500` — any unexpected error (fallback handler)

---

## Notes on Design Choices

- **Storage**: A file-backed repository (`ExpenseRepository`) reads/writes the full
  list to `data/expenses.json` on each operation, guarded by a `ReentrantLock` for
  thread safety. This keeps the project dependency-free (no DB setup needed) while
  still persisting data across restarts — easy to swap for JPA/a real database later
  since the repository is cleanly separated behind its own class.
- **Layered architecture**: Controller → Service → Repository, standard Spring Boot
  practice, keeps validation/business logic out of the controller.
- **IDs**: Auto-generated server-side (sequential), ignoring any `id` sent by the client.

## Possible Future Enhancements

- Switch storage to Spring Data JPA + H2/PostgreSQL
- Add update (`PUT`) endpoint
- Add pagination and sorting on `GET /api/expenses`
- Add date-range filtering
- Add Swagger/OpenAPI docs (springdoc-openapi)
- Add authentication (per-user expense tracking)
