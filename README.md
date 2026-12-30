# 🛡️ RateShield

[![Java 21](https://img.shields.io/badge/Java-21-orange.svg?style=flat-square&logo=openjdk)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.4-brightgreen.svg?style=flat-square&logo=springboot)](https://spring.io/projects/spring-boot)
[![Build Tool](https://img.shields.io/badge/Build-Maven-C71A36.svg?style=flat-square&logo=apachemaven)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

> **API Rate Limiting, Idempotency & Resilience Service** built from scratch with **Java 21** and **Spring Boot 4.1**.

RateShield acts as a protective layer in front of backend REST endpoints to safeguard services against traffic spikes, abusive clients, and duplicate write operations (such as double-clicked payments or retried mobile network requests).

---

## 📋 Table of Contents
- [Why RateShield?](#-why-rateshield)
- [Architecture & Request Flow](#-architecture--request-flow)
- [Core Features & Roadmap](#-core-features--roadmap)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [API Endpoints (Planned)](#-api-endpoints-planned)
- [Response Headers & Error Contract](#-response-headers--error-contract)
- [Author](#-author)

---

## 🎯 Why RateShield?

In production backend systems, exposed APIs face two common reliability risks:
1. **Traffic Spikes & Abuse:** A single misbehaving script or client can flood an endpoint, exhausting threads, memory, and database connections.
2. **Duplicate Requests:** Unstable mobile networks often cause clients to retry `POST` requests, risking duplicate orders or double charges.

RateShield solves both concerns at the **request boundary**—before traffic ever reaches controllers or business logic—while returning standardized HTTP status codes and clean JSON error responses.

---

## 🏗️ Architecture & Request Flow

Every incoming HTTP request passes through a strict pipeline before invoking business logic:

```text
Client Request
      │
      ▼
┌──────────────────────────────┐
│      RateLimitFilter         │  (OncePerRequestFilter)
│  Checks client quota/window  │
└──────────────┬───────────────┘
               │
        ┌──────┴──────┐
        │             │
   Exceeded?      Allowed
        │             │
        ▼             ▼
  HTTP 429      ┌──────────────────────────────┐
  Too Many      │      Idempotency Check       │
  Requests      │  Checks Idempotency-Key hdr  │
                └──────────────┬───────────────┘
                               │
                        ┌──────┴──────┐
                        │             │
                  Duplicate?       New Key
                        │             │
                        ▼             ▼
                  Return Cached  ┌────────────────────┐
                  JSON Response  │  OrderController   │
                                 │  (Business Logic)  │
                                 └─────────┬──────────┘
                                           │
                                           ▼
                                  HTTP 200 / 201 JSON
```

---

## 🚀 Core Features & Roadmap

- [x] **Phase 0:** Project scaffolding with Spring Boot 4.1.4, Java 21, and Maven
- [ ] **Phase 1:** Sample protected API (`/api/v1/health`, `/api/v1/orders`) with Jakarta Bean Validation
- [ ] **Phase 1:** Centralized exception handling (`@RestControllerAdvice`) with standardized `ApiError` responses
- [ ] **Phase 2:** Servlet-level rate limiting filter (`OncePerRequestFilter`) with **Fixed Window** and **Token Bucket** algorithms
- [ ] **Phase 2:** Standard rate-limit HTTP response headers (`X-RateLimit-Limit`, `X-RateLimit-Remaining`, `Retry-After`)
- [ ] **Phase 3:** `Idempotency-Key` support to prevent duplicate `POST` execution
- [ ] **Phase 4:** Distributed rate limiting backed by **Redis** (scaling beyond single-instance `ConcurrentHashMap`)
- [ ] **Phase 5:** Automated unit and integration tests using **JUnit 5** and **MockMvc**

---

## 🛠️ Tech Stack

| Category | Technology |
| :--- | :--- |
| **Language** | Java 21 (Records, Pattern Matching) |
| **Framework** | Spring Boot 4.1.4 (Spring Web, Validation) |
| **Build Tool** | Maven (Wrapper included) |
| **Caching / State** | In-Memory `ConcurrentHashMap` *(v1)* → Redis *(v2)* |
| **Testing** | JUnit 5, MockMvc |
| **Version Control** | Git & GitHub |

---

## 📂 Project Structure

```text
src/main/java/com/manoj/rateshield
├── controller        # Sample protected REST controllers (OrderController)
├── dto               # Immutable Java record DTOs (OrderRequest, OrderResponse, ApiError)
├── exception         # Custom exceptions & GlobalExceptionHandler (@RestControllerAdvice)
├── filter            # Servlet filters intercepting requests before controllers
└── service           # Rate limiting algorithms & idempotency logic
```

---

## 💻 Getting Started

### Prerequisites
- **JDK 21** or higher
- **Git**
- Maven *(optional — project includes the `./mvnw` wrapper)*

### Run Locally
```bash
# 1. Clone the repository
git clone https://github.com/Manojkumar0721/rateshield.git
cd rateshield

# 2. Build and run the application
./mvnw spring-boot:run
```

The server will start on **`http://localhost:8080`**.

### Run Tests
```bash
./mvnw test
```

---

## 📡 API Endpoints (Planned)

| Method | Endpoint | Description | Rate Limited |
| :--- | :--- | :--- | :---: |
| `GET` | `/api/v1/health` | Health check endpoint for rapid request testing | Yes |
| `POST` | `/api/v1/orders` | Creates a sample order (supports `Idempotency-Key` header) | Yes |

---

## 📑 Response Headers & Error Contract

### Rate-Limit Headers
Every rate-limited response includes standard headers to help clients adapt their request rate:
```http
X-RateLimit-Limit: 10
X-RateLimit-Remaining: 7
Retry-After: 42
```

### Structured Error Response (`429 Too Many Requests`)
```json
{
  "timestamp": "2026-12-30T15:30:00Z",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Please retry after 42 seconds.",
  "path": "/api/v1/orders"
}
```

---

## 👨‍💻 Author

**Manoj Kumar Y** — Java Backend Developer  
- GitHub: [@Manojkumar0721](https://github.com/Manojkumar0721)
- LinkedIn: [manojkumar0721](https://www.linkedin.com/in/manojkumar0721)

---

*Built with a focus on understanding Spring request lifecycle, concurrency, and resilient API design from first principles.*