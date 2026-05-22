# CRM System

This is a REST API for sellers, transactions, and simple sales analytics.

## Features

- Create, read, update, and delete sellers.
- Create and read transactions.
- Get all transactions for one seller.
- Analytics:
    - top seller for a period;
    - sellers with total sales below an amount;
    - best active period for a seller by transaction count.
- Delete uses the `deletedAt` field. Deleted sellers are not shown in main requests and are not used in analytics.
- Database migrations use Flyway.

## Technologies and Dependencies

- Java 21
- Spring Boot 3.5.14
- Spring Web
- Spring Data JPA
- Spring Validation
- PostgreSQL
- Flyway
- Lombok
- Gradle
- JUnit 5, Mockito, AssertJ
- H2 for tests

## Requirements

- JDK 21
- Docker and Docker Compose
- PostgreSQL, if you do not use Docker Compose

## Configuration

Main database settings are in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/crm}
    username: ${DB_USERNAME:shift}
    password: ${DB_PASSWORD:shift}
```

Docker Compose uses the `.env` file for PostgreSQL:

```env
POSTGRES_USER=shift
POSTGRES_PASSWORD=shift
POSTGRES_DB=crm
```

If you start the app with `./gradlew bootRun`, the database must be on `localhost:5432`.
If the app runs inside a Docker network, use service name `db` instead of `localhost`.

## Build and Run

1. Start PostgreSQL:

```bash
docker compose up -d
```

2. Start the app:

```bash
./gradlew bootRun
```

3. Run tests:

```bash
./gradlew test
```

After start, the API is here:

```text
http://localhost:8080
```

## Database Migrations

The first database schema is here:

```text
src/main/resources/db/migration/V1__init_schema.sql
```

Flyway runs migrations when the app starts.

## API

### Sellers

#### Create a seller

```http
POST /sellers
```

```bash
curl -X POST http://localhost:8080/sellers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John",
    "contactInfo": "john@example.com"
  }'
```

Response `201 Created`:

```json
{
  "id": 1,
  "name": "John",
  "contactInfo": "john@example.com",
  "registrationDate": "2026-05-22T10:00:00"
}
```

#### Get all sellers

```bash
curl http://localhost:8080/sellers
```

#### Get seller by id

```bash
curl http://localhost:8080/sellers/1
```

#### Update a seller

```http
PATCH /sellers/{id}
```

```bash
curl -X PATCH http://localhost:8080/sellers/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Smith",
    "contactInfo": "john.smith@example.com"
  }'
```

#### Delete a seller

This is a soft delete. The row stays in the database, but `deletedAt` is set.

```bash
curl -X DELETE http://localhost:8080/sellers/1
```

Response: `204 No Content`.

#### Get seller transactions

```bash
curl http://localhost:8080/sellers/1/transactions
```

### Transactions

#### Create a transaction

```http
POST /transactions
```

`paymentType`: `CASH`, `CARD`, `TRANSFER`.

```bash
curl -X POST http://localhost:8080/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "sellerId": 1,
    "amount": 500.00,
    "paymentType": "CASH"
  }'
```

Response `201 Created`:

```json
{
  "Id": 1,
  "sellerId": 1,
  "amount": 500.00,
  "paymentType": "CASH",
  "transactionDate": "2026-05-22T10:05:00"
}
```

#### Get all transactions

```bash
curl http://localhost:8080/transactions
```

#### Get transaction by id

```bash
curl http://localhost:8080/transactions/1
```

### Analytics

#### Get top seller for a period

```http
GET /sellers/top-seller?period=MONTH
```

`period`: `DAY`, `MONTH`, `QUARTER`, `YEAR`.

```bash
curl "http://localhost:8080/sellers/top-seller?period=MONTH"
```

Response:

```json
{
  "sellerId": 1,
  "name": "John",
  "totalAmount": 1500.00
}
```

#### Get sellers with sales below amount for custom dates

```http
GET /sellers/sum-bellow?amount=1000&from=2026-05-01 00:00:00&to=2026-05-31 23:59:59
```

```bash
curl "http://localhost:8080/sellers/sum-bellow?amount=1000&from=2026-05-01%2000:00:00&to=2026-05-31%2023:59:59"
```

#### Get sellers with sales below amount for a period

```http
GET /sellers/sum-bellow-by-period?amount=1000&period=MONTH
```

```bash
curl "http://localhost:8080/sellers/sum-bellow-by-period?amount=1000&period=MONTH"
```

#### Get best transaction period for a seller

```http
GET /sellers/{id}/best-transaction-period?window=10
```

`window` is the size of the time window in days. Default value is `10`.

```bash
curl "http://localhost:8080/sellers/1/best-transaction-period?window=10"
```

Response:

```json
{
  "from": "2026-05-01T10:00:00",
  "to": "2026-05-08T12:00:00",
  "transactionCount": 5
}
```

## Validation and Errors

- `400 Bad Request`: wrong id, request body, enum, or period.
- `404 Not Found`: seller or transaction is not found.
- For a new transaction, `sellerId`, `amount`, and `paymentType` are required.
- `amount` must be positive.
- A deleted seller is not available for read, update, new transactions, and analytics.
