# Personal Blogging Platform API

A RESTful backend for a personal blog, built with Java 21 and Spring Boot. It supports creating, reading, updating and deleting articles, tagging them, and searching with filters, pagination and sorting.

## Features

- Full CRUD for articles (`GET`, `POST`, `PUT`, `DELETE`)
- Many-to-many tags, normalized (trimmed, lowercase) and reused across articles
- Filter by tag and by publishing date range
- Pagination and whitelisted sorting with a stable tie-breaker
- Request validation with field-by-field error messages
- Consistent JSON error format for every failure
- Interactive API documentation (Swagger UI / OpenAPI)
- Unit, controller (MockMvc) and integration tests against a real MySQL database
- Configuration through environment variables, with separate `test` and `prod` profiles

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3 (Spring Web, Spring Data JPA, Bean Validation) |
| Database | MySQL |
| Build | Maven |
| Docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, AssertJ, MockMvc |

## Architecture

```
Client (Postman / Blog UI)
        |  HTTP + JSON
        v
Controller   -> HTTP only: routing, status codes, DTOs
        |
        v
Service      -> business rules: tag normalization, date defaults, input checks
        |
        v
Repository   -> Spring Data JPA + Specifications
        |
        v
MySQL
```

- **Entities** (`Article`, `Tag`) mirror the database and are never exposed over HTTP.
- **DTOs** (`ArticleRequest`, `ArticleResponse`, `PageResponse`, `ErrorResponse`) define the API contract.
- **`GlobalExceptionHandler`** turns exceptions into consistent 4xx responses.

## Database Schema

```
articles                    article_tags               tags
--------                    ------------               ----
id            BIGINT PK  <- article_id  BIGINT FK
title         VARCHAR(255)  tag_id      BIGINT FK ->   id    BIGINT PK
content       TEXT          PK (article_id, tag_id)    name  VARCHAR(50) UNIQUE
published_at  DATETIME
created_at    DATETIME
updated_at    DATETIME
```

Articles and tags are **many-to-many**, linked through the `article_tags` join table. The composite primary key prevents the same tag being attached to an article twice.

## API Endpoints

| Method | URL | Description | Success |
|---|---|---|---|
| GET | `/api/articles` | List articles (filter, paginate, sort) | 200 |
| GET | `/api/articles/{id}` | Get one article | 200 |
| POST | `/api/articles` | Create an article | 201 |
| PUT | `/api/articles/{id}` | Replace an article | 200 |
| DELETE | `/api/articles/{id}` | Delete an article | 204 |

### Query parameters for `GET /api/articles`

| Parameter | Default | Description |
|---|---|---|
| `tag` | none | Tag name, case-insensitive |
| `publishedAfter` | none | `yyyy-MM-dd`, from the start of that day |
| `publishedBefore` | none | `yyyy-MM-dd`, includes the whole day |
| `page` | `0` | Zero-based page index |
| `size` | `10` | Page size, 1 to 100 |
| `sort` | `publishedAt,desc` | `field,direction`. Fields: `publishedAt`, `createdAt`, `updatedAt`, `title` |

### Examples

**Create an article**

```http
POST /api/articles
Content-Type: application/json

{
  "title": "Why I Love Spring Boot",
  "content": "It removes a lot of boilerplate.",
  "publishedAt": "2026-05-01T08:00:00",
  "tags": ["Java", "Spring"]
}
```

Response `201 Created` with header `Location: /api/articles/7`:

```json
{
  "id": 7,
  "title": "Why I Love Spring Boot",
  "content": "It removes a lot of boilerplate.",
  "publishedAt": "2026-05-01T08:00:00",
  "createdAt": "2026-05-02T11:15:30.123456",
  "updatedAt": "2026-05-02T11:15:30.123456",
  "tags": ["java", "spring"]
}
```

**List with filters**

```http
GET /api/articles?tag=java&publishedAfter=2026-01-01&sort=title,asc&page=0&size=5
```

```json
{
  "content": [ { "id": 7, "title": "Why I Love Spring Boot", "...": "..." } ],
  "page": 0,
  "size": 5,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

**Validation error** (`400 Bad Request`)

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2026-05-02T11:20:00.000000",
  "errors": { "title": "Title is required" }
}
```

**Not found** (`404 Not Found`)

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Article not found with id: 999",
  "timestamp": "2026-05-02T11:21:00.000000"
}
```

## Running Locally

### Prerequisites

- Java 21
- MySQL 8 or newer
- Maven (or use the included `mvnw` wrapper)

### 1. Set up MySQL

```sql
CREATE DATABASE blog_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'blog_user'@'localhost' IDENTIFIED BY 'choose-a-strong-password';
GRANT ALL PRIVILEGES ON blog_db.* TO 'blog_user'@'localhost';
FLUSH PRIVILEGES;
```

Tables are created automatically by Hibernate on first start.

### 2. Configure environment variables

| Variable | Required | Default | Purpose |
|---|---|---|---|
| `DB_PASSWORD` | **Yes** | none | Database password |
| `DB_URL` | No | `jdbc:mysql://localhost:3306/blog_db` | JDBC URL |
| `DB_USERNAME` | No | `blog_user` | Database user |
| `DDL_AUTO` | No | `update` | Hibernate schema mode |
| `SHOW_SQL` | No | `false` | Print generated SQL |
| `SWAGGER_ENABLED` | No | `true` | Toggle Swagger UI |

PowerShell:

```powershell
$env:DB_PASSWORD="your-password"
.\mvnw.cmd spring-boot:run
```

Linux / macOS:

```bash
export DB_PASSWORD=your-password
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`.

### 3. Explore

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Testing with Postman

1. Create a request with method **POST** and URL `http://localhost:8080/api/articles`.
2. Under **Body**, choose **raw** and **JSON**, then paste the create example above.
3. Send it and check for `201` and the `Location` header.
4. Try `GET /api/articles`, then the filter, paging and sorting parameters.
5. Try invalid input (an empty title, `size=500`, an unknown ID) and check the error format.

## Running the Tests

Create a separate test database (tests delete all rows, so **never** point them at your real data):

```sql
CREATE DATABASE blog_test_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT ALL PRIVILEGES ON blog_test_db.* TO 'blog_user'@'localhost';
```

Then, with `DB_PASSWORD` set:

```bash
./mvnw test
```

| Test type | What it verifies |
|---|---|
| Unit (Mockito) | Service business rules, no database |
| Controller (`@WebMvcTest`) | Status codes, JSON, validation, error format |
| Integration (`@SpringBootTest`) | The full stack against MySQL: SQL, mappings, filters |

## Production Notes

Run with `SPRING_PROFILES_ACTIVE=prod`. This sets `ddl-auto=validate` and disables Swagger. The schema must exist beforehand (see Future Improvements).

## Security Status

SQL injection is prevented through parameterized queries, mass assignment through request DTOs, and oversized or malicious input through validation, a maximum page size and a sort whitelist. Secrets are read from environment variables.

**This API has no authentication or authorization yet.** Anyone who can reach it can create, change or delete articles. Do not expose it publicly with data you care about.

## Future Improvements

- Authentication and authorization with Spring Security, JWT and BCrypt (reads public, writes protected)
- Rate limiting
- Flyway database migrations instead of Hibernate schema updates
- Dedicated tag endpoints (list, rename, remove unused tags)
- Draft and published states, and full-text search
- Testcontainers for self-contained integration tests
- CORS configuration for a browser-based frontend
- A catch-all error handler with correct handling of framework exceptions (such as 405)
- API versioning (`/api/v1/...`)
- GitHub Actions CI to run the tests on every push
