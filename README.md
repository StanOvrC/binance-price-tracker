# Binance Price Tracker Service

A RESTful service built with Spring Boot that periodically fetches the average price of a trading pair from the Binance Spot API, stores the price history in PostgreSQL, and provides analytical endpoints (latest price, average price over a period, paginated history, and price trend calculation).

## Tech Stack
* **Java 21**
* **Spring Boot** (Web, Data JPA, Validation, Scheduling)
* **PostgreSQL** + **Flyway** (Database schema migrations)
* **Docker & Docker Compose**
* **JUnit 5, Mockito, Testcontainers**

---

## Environment Variables

The service can be configured using the following environment variables:

| Variable | Description | Default Value |
| :--- | :--- | :--- |
| `BINANCE_POLL_INTERVAL` | Polling interval for Binance API in ISO-8601 format | `PT30S` (30 seconds) |
| `BINANCE_SYMBOL` | Trading pair symbol to track | `BNBUSDT` |
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/pricedb` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | `root` |

---

## Quick Start

### Option 1: Run Everything via Docker Compose
Builds and starts both the PostgreSQL database and the application service with a single command:
```bash
docker compose up --build
```
The service will be available at `http://localhost:8080`.

### Option 2: Run Locally
1. Start the PostgreSQL database container:
   ```bash
   docker compose up -d db
   ```
2. Run the Spring Boot application:
   ```bash
   ./mvnw spring-boot:run
   ```

### Running Tests (Unit + Testcontainers Integration)
Make sure Docker is running, then execute:
```bash
./mvnw test
```

---

## REST API Endpoints

*(Note: `from` and `to` parameters accept timestamps in ISO-8601 UTC format, e.g., `2026-11-01T00:00:00Z`)*

### 1. Get Latest Saved Price
Returns the most recent price record stored in the database.

**Request:**
```http
GET http://localhost:8080/api/v1/prices/latest
```
**Response (`200 OK`):**
```json
{
  "symbol": "BNBUSDT",
  "price": 592.41000000,
  "fetchedAt": "2026-11-02T10:00:00Z"
}
```

### 2. Get Average Price for a Period `[from, to]`
Calculates the average price over the specified time interval.

**Request:**
```http
GET http://localhost:8080/api/v1/prices/average?from=2026-11-01T00:00:00Z&to=2026-11-03T00:00:00Z
```
**Response (`200 OK`):**
```json
{
  "averagePrice": 591.85000000
}
```

### 3. Get Paginated Price History for a Period `[from, to]`
Returns saved price records within the specified time interval with pagination.

**Request:**
```http
GET http://localhost:8080/api/v1/prices?from=2026-11-01T00:00:00Z&to=2026-11-03T00:00:00Z&page=0&size=20
```
**Response (`200 OK`):**
```json
{
  "items": [
    {
      "symbol": "BNBUSDT",
      "price": 592.41000000,
      "fetchedAt": "2026-11-02T10:00:00Z"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "hasNext": false
}
```

### 4. Get Price Trend for a Period `[from, to]`
Calculates the price trend (`UPWARD`, `DOWNWARD`, `FLAT`) by comparing the first and last recorded prices within the interval.

**Request:**
```http
GET http://localhost:8080/api/v1/prices/trend?from=2026-11-01T00:00:00Z&to=2026-11-03T00:00:00Z
```
**Response (`200 OK`):**
```json
{
   "symbol": "BNBUSDT",
   "start_date": "2026-11-01T00:00:00Z",
   "end_date": "2026-11-03T00:00:00Z",
   "trend": "UPWARD"
}
```