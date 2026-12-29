# Fake Store E-Commerce Backend

A RESTful e-commerce backend built with **Spring Boot 4.2.1**, **Spring Data JPA**, **Hibernate**, **MySQL**, **Jakarta Bean Validation**, and **Maven Wrapper**.

On startup, the application idempotently imports all **20 original products** from [https://fakestoreapi.com/products](https://fakestoreapi.com/products) into MySQL (`fakestore_db`), preserving their original IDs (`1`–`20`) and product details without creating duplicates.

> **Java Version Note:** The project targets **Java 21** bytecode (`<java.version>21</java.version>`, `<maven.compiler.release>21</maven.compiler.release>`). In the development environment used to build this project, JDK 24.0.2 is installed and compiles cleanly to Java 21 bytecode.

---

## Architecture & Layer Responsibilities

```
src/main/java/com/fakestore/backend/
├── config/         # Infrastructure beans (RestClient) & idempotent Fake Store API data seeder
├── controller/     # HTTP routing, request binding, @Valid triggers, HTTP status codes
├── dto/            # Request/response contracts decoupled from JPA entities
├── entity/         # JPA entities (Product, @Embeddable Rating) mapped to MySQL tables
├── exception/      # Custom exceptions & @RestControllerAdvice global error handler
├── mapper/         # Clean translation between DTOs and Entities
├── repository/     # Spring Data JPA derived queries (parameterized SQL)
└── service/        # Business rules, transactions, validation, pagination guards
```

### Key Implementation Decisions
- **`BigDecimal` for currency:** Prevents floating-point rounding bugs (`precision = 10, scale = 2`).
- **`@Embeddable Rating`:** Stored as `rating_rate` and `rating_count` columns inside `products` to avoid unnecessary joins for a strictly 1:1 owned value object.
- **Preserving original IDs (1–20):** `FakeStoreDataInitializer` inserts missing original products using parameterized `JdbcTemplate` inserts. This keeps Hibernate's `IDENTITY` auto-increment cleanly reserved for new products created via `POST /api/products` (IDs `21+`).
- **Separate DTOs for `POST`/`PUT` vs `PATCH`:** Prevents ID over-posting and enforces full validation on create/replace while permitting optional partial updates on `PATCH`.
- **No hardcoded secrets:** Database credentials are supplied exclusively via environment variables (`DB_USERNAME`, `DB_PASSWORD`).
- **Global exception handling:** `@RestControllerAdvice` returns consistent JSON error payloads without leaking stack traces.

---

## Prerequisites

- **Java 21+** (JDK 21 recommended; compiles with `--release 21`)
- **MySQL Server 8.0+** running locally on port `3306`
- **Git Bash** (or PowerShell / terminal)
- Maven is **not** required globally because the Maven Wrapper (`./mvnw` / `mvnw.cmd`) is included.

---

## Setup & Running (Git Bash)

1. **Set MySQL environment variables** (never commit real passwords):

```bash
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
# Optional overrides:
# export DB_URL="jdbc:mysql://localhost:3306/fakestore_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
# export FAKESTORE_SEED_ENABLED="true"
```

2. **Compile and run automated tests** (uses in-memory H2, no MySQL required):

```bash
./mvnw test
```

3. **Start the application on port `8082`:**

```bash
./mvnw spring-boot:run
```

Or use the interactive launcher scripts (they prompt for credentials cleanly without saving them):
- **Git Bash:** `./start.sh`
- **Windows:** double-click `start.bat`

### Optional Manual SQL Import

If you want to inspect or import the database directly in MySQL Workbench or the MySQL CLI, run [database/fakestore_db.sql](database/fakestore_db.sql). It creates `fakestore_db`, the `products` table, and idempotently inserts all **20 original products** (`INSERT IGNORE`, preserving IDs `1`–`20`).

On first launch, Hibernate creates the `products` table in `fakestore_db` and `FakeStoreDataInitializer` imports all 20 original products from `https://fakestoreapi.com/products`. Restarting the app skips existing IDs so no duplicates are created.

---

## REST API Endpoints

Base URL: `http://localhost:8082/api/products`

| Method | Endpoint | Description | Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products` | Retrieve all products | `200 OK` |
| `GET` | `/api/products/paged?page=0&size=5&sortBy=id&sortDir=asc` | Retrieve paginated & sorted products | `200 OK` |
| `GET` | `/api/products/{id}` | Retrieve product by ID | `200 OK` / `404` |
| `POST` | `/api/products` | Create a new product | `201 Created` / `400` |
| `PUT` | `/api/products/{id}` | Completely update a product | `200 OK` / `400` / `404` |
| `PATCH` | `/api/products/{id}` | Partially update a product | `200 OK` / `400` / `404` |
| `DELETE` | `/api/products/{id}` | Delete a product | `204 No Content` / `404` |
| `GET` | `/api/products/search/partial?title=jacket` | Search by partial title (case-insensitive) | `200 OK` |
| `GET` | `/api/products/search/exact?title=...` | Search by exact title (case-insensitive) | `200 OK` |
| `GET` | `/api/products/search/price?price=55.99` | Search by exact price | `200 OK` |
| `GET` | `/api/products/search/title-and-price?title=...&price=...` | Search by exact title & exact price | `200 OK` |
| `GET` | `/api/products/category/{category}` | Filter by category (case-insensitive) | `200 OK` |
| `GET` | `/api/products/filter/price-range?min=20&max=100` | Filter by price range (`min <= max`) | `200 OK` / `400` |

### Sample `curl` Commands (Git Bash)

```bash
# List all products
curl -s http://localhost:8082/api/products

# Pagination & sorting
curl -s "http://localhost:8082/api/products/paged?page=0&size=5&sortBy=price&sortDir=desc"

# Get by ID
curl -s http://localhost:8082/api/products/1

# Search & Filter
curl -s "http://localhost:8082/api/products/search/partial?title=cotton"
curl -s "http://localhost:8082/api/products/search/exact?title=Mens%20Cotton%20Jacket"
curl -s "http://localhost:8082/api/products/search/price?price=55.99"
curl -s "http://localhost:8082/api/products/search/title-and-price?title=Mens%20Cotton%20Jacket&price=55.99"
curl -s "http://localhost:8082/api/products/category/electronics"
curl -s "http://localhost:8082/api/products/filter/price-range?min=50&max=120"

# Create a temporary product
curl -i -X POST http://localhost:8082/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Temporary Test Item",
    "price": 19.99,
    "description": "Created for CRUD testing",
    "category": "electronics",
    "image": "https://example.com/test.png",
    "rating": { "rate": 4.5, "count": 12 }
  }'

# Full update (PUT) - replace 21 with the returned ID
curl -i -X PUT http://localhost:8082/api/products/21 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Temporary Item",
    "price": 24.99,
    "description": "Fully replaced via PUT",
    "category": "electronics",
    "image": "https://example.com/test-updated.png",
    "rating": { "rate": 4.8, "count": 20 }
  }'

# Partial update (PATCH)
curl -i -X PATCH http://localhost:8082/api/products/21 \
  -H "Content-Type: application/json" \
  -d '{ "price": 29.99 }'

# Delete temporary product
curl -i -X DELETE http://localhost:8082/api/products/21
```

---

## AI Assistance Disclosure

This project was developed with the assistance of an AI coding mentor (Antigravity) for architecture design, Spring Boot 4 modular configuration, code scaffolding, test creation, and documentation. All requirements, security practices, and test results should be reviewed and verified by the developer before submission.
