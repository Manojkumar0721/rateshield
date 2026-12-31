# 🛡️ RateShield

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg?style=flat-square&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.4-brightgreen.svg?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Redis](https://img.shields.io/badge/Redis-7-DC382D.svg?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)
[![Build Tool](https://img.shields.io/badge/Build-Maven-C71A36.svg?style=flat-square&logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

> **Distributed API Rate Limiting, Idempotency & Resilience Service** built from scratch with **Java 21**, **Spring Boot 4.1.4**, and **Redis 7**.

RateShield acts as a protective layer in front of backend REST endpoints to safeguard services against traffic spikes, abusive clients, and duplicate write operations (such as double-clicked payments or retried mobile network requests).

---

## 📋 Table of Contents
- [Why RateShield?](#-why-rateshield)
- [Architecture & Request Flow](#-architecture--request-flow)
- [Core Features & Roadmap](#-core-features--roadmap)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [API Endpoints](#-api-endpoints)
- [Response Headers & Error Contract](#-response-headers--error-contract)
- [Inspecting Live Redis Keys](#-inspecting-live-redis-keys)
- [Author](#-author)

---

## 🎯 Why RateShield?

In production backend systems, exposed APIs face two common reliability risks:
1. **Traffic Spikes & Abuse:** A single misbehaving script or client can flood an endpoint, exhausting threads, memory, and database connections.
2. **Duplicate Requests:** Unstable mobile networks often cause clients to retry `POST` requests, risking duplicate orders or double charges.

RateShield solves both concerns at the **request boundary**—before traffic ever reaches controllers or business logic—while returning standardized HTTP status codes and clean JSON error responses. Migrating from an initial in-memory `ConcurrentHashMap` to **Redis** ensures rate-limit counters and idempotency records remain atomic, fast, restart-safe, and consistent across multiple application instances.

---

## 🏗️ Architecture & Request Flow

Every incoming HTTP request passes through a strict pipeline before invoking business logic:

```text
Client Request
      │
      ▼
┌──────────────────────────────┐
│      RateLimitFilter         │  (OncePerRequestFilter)
│  Checks Redis atomic counter │  key: rate_limit:{api-key|ip}
└──────────────┬───────────────┘
               │
        ┌──────┴──────┐
        │             │
   Exceeded?      Allowed
        │             │
        ▼             ▼
  HTTP 429      ┌──────────────────────────────┐
  Too Many      │      Idempotency Check       │  (Redis TTL: 5 min)
  Requests      │  Checks Idempotency-Key hdr  │  key: idempotency:{key}
                └──────────────┬───────────────┘
                               │
                        ┌──────┴──────┐
                        │             │
                  Duplicate?       New Key
                        │             │
                        ▼             ▼
                  Return Cached  ┌────────────────────┐
                  JSON Response  │  OrderController   │
                  (HTTP 200 OK)  │  (Business Logic)  │
                  X-Idempotent-  └─────────┬──────────┘
                  Replay: true             │
                                           ▼
                                  HTTP 201 Created JSON
```

---

## 🚀 Core Features & Roadmap

- [x] **Phase 0:** Project scaffolding with Spring Boot 4.1.4, Java 21, and Maven
- [x] **Phase 1:** Sample protected API (`/api/v1/health`, `/api/v1/orders`) with Jakarta Bean Validation
- [x] **Phase 1:** Centralized exception handling (`@RestControllerAdvice`) with standardized `ApiError` responses
- [x] **Phase 2:** Servlet-level rate limiting filter (`OncePerRequestFilter`) with **Fixed Window** algorithm
- [x] **Phase 2:** Standard rate-limit HTTP response headers (`X-RateLimit-Limit`, `X-RateLimit-Remaining`, `Retry-After`)
- [x] **Phase 3:** `Idempotency-Key` support with `X-Idempotent-Replay: true` header to prevent duplicate `POST` execution
- [x] **Phase 4:** Distributed rate limiting and idempotency storage backed by **Redis 7** with automatic TTL expiration (upgraded from in-memory `ConcurrentHashMap`)
- [ ] **Phase 5:** Automated unit and integration tests using **JUnit 5** and **MockMvc**

---

## 🛠️ Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language** | Java 21 (Records) |
| **Framework** | Spring Boot 4.1.4 (Spring Web, Validation, Spring Data Redis) |
| **JSON Serialization** | Jackson 3 (`tools.jackson.databind.ObjectMapper`) |
| **Distributed Cache / State** | Redis 7 (`StringRedisTemplate` with atomic `INCR` and TTL) |
| **Containerization** | Docker |
| **Build Tool** | Maven (Wrapper included) |
| **Testing** | Postman *(manual verification)*, JUnit 5 & MockMvc *(planned)* |
| **Version Control** | Git & GitHub |

---

## 📂 Project Structure

```text
src/main/java/com/manoj/rateshield
├── controller        # Sample protected REST controllers (OrderController)
├── dto               # Immutable Java record DTOs (OrderRequest, OrderResponse, ApiError)
├── exception         # Custom exceptions & GlobalExceptionHandler (@RestControllerAdvice)
├── filter            # Servlet filters intercepting requests before controllers (RateLimitFilter)
└── service           # Redis-backed RateLimiterService & IdempotencyService
```

---

## 💻 Getting Started

### Prerequisites
- **JDK 21** or higher
- **Docker** (to run Redis locally)
- **Git**
- Maven *(optional — project includes the `./mvnw` wrapper)*

### Run Locally

1. **Start Redis using Docker:**
   ```bash
   docker run -d --name rateshield-redis -p 6379:6379 redis:7-alpine
   ```
   Verify Redis is running:
   ```bash
   docker exec rateshield-redis redis-cli ping
   # Output: PONG
   ```

2. **Clone the repository:**
   ```bash
   git clone https://github.com/Manojkumar0721/rateshield.git
   cd rateshield
   ```

3. **Run the Spring Boot application:**
   ```bash
   ./mvnw spring-boot:run
   ```

The server will start on **`http://localhost:8080`**.

---

## 📡 API Endpoints

| Method | Endpoint | Description | Rate Limited |
| :--- | :--- | :--- | :---: |
| `GET` | `/api/v1/health` | Health check endpoint for rapid request testing | Yes (5 req / 60s) |
| `POST` | `/api/v1/orders` | Creates a sample order (supports `Idempotency-Key` header) | Yes (5 req / 60s) |

*Clients are identified by the `X-API-Key` header, falling back to the remote IP address if not provided.*

---

## 📑 Response Headers & Error Contract

### Rate-Limit Headers
Every rate-limited response includes standard headers so clients can adapt their request rate:
```http
X-RateLimit-Limit: 5
X-RateLimit-Remaining: 4
Retry-After: 42
```

### Idempotency Replay Header
When a `POST /api/v1/orders` request is retried with a previously processed `Idempotency-Key` (within the 5-minute TTL), the cached response is returned immediately:
```http
HTTP/1.1 200 OK
X-Idempotent-Replay: true
```

### Structured Error Response (`429 Too Many Requests`)
```json
{
  "timestamp": "2026-12-31T06:30:00Z",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Try again in 42 seconds.",
  "path": "/api/v1/health"
}
```

---

## 🔍 Inspecting Live Redis Keys

After sending requests via Postman or `curl`, you can inspect the keys and TTLs stored in Redis:

```bash
# List all active keys
docker exec rateshield-redis redis-cli keys "*"

# View a cached idempotency response
docker exec rateshield-redis redis-cli get idempotency:order-redis-001

# Check remaining TTL (in seconds)
docker exec rateshield-redis redis-cli ttl idempotency:order-redis-001
```

---

## 👨‍💻 Author

**Manoj Kumar Y** — Java Backend Developer  
- GitHub: [@Manojkumar0721](https://github.com/Manojkumar0721)
- LinkedIn: [manojkumar0721](https://www.linkedin.com/in/manojkumar0721)

---

*Built with a focus on understanding Spring request lifecycle, distributed state with Redis, concurrency, and resilient API design from first principles.*