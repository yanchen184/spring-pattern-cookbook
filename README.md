# Interview API Demo

> **Spring Boot 後端設計模式作品集** — 不是面試題庫，是「6 個面試常問場景」的**可跑、有測試、有 git history** 的完整實作。
>
> 給想看我 Java 後端能力的人：直接 clone 起來跑，每個 feature 都在獨立 branch、有自己的 merge commit，commit message 帶設計意圖。

**作者**：陳彥彤 YC（Java 後端 8 年）｜[bobchen184@gmail.com](mailto:bobchen184@gmail.com) ｜ [品牌站](https://yanchen184.github.io/ai-lecturer-bob/)

---

## 這個 repo 在展示什麼

| 場景 | 用到的東西 | 重點 |
|---|---|---|
| 1. Event-Driven 通知中心 | Template Method + Observer + `@TransactionalEventListener` | 交易提交後才發通知，rollback 不噴 spam |
| 2. Webhook + REST Tax Rate | HMAC-SHA256 簽章驗證 + 本地快取 + fallback scheduler | 外部稅率推送 + 主動拉取雙保險 |
| 3. Strategy Pattern 計價 | 5 種 Calculator + Factory 自動發現 | 加新類別只新增 Calculator 不動既有 code |
| 4. API Rate Limiting | Sliding Window Log / Counter 兩種演算法 + AOP | 39 個單元測試覆蓋演算法正確性 |
| 5. 階層式 Custom Exception | `BaseApiException` + `ErrorCode` enum + 統一 `ErrorResponse` | 錯誤碼分類（E1xxx-E9xxx）+ trace ID |
| 6. Scheduled Data Export | `@Scheduled` + ShedLock 分散式鎖 + checkpoint 續傳 | 30 分鐘批次匯出，失敗可重試 |

每個場景都有對應的 feature branch + merge commit，看 git log 可以追每個設計決策。

---

## Version
**1.0.0**

## Tech Stack
- Java 17
- Spring Boot 3.2.5
- Spring Data JPA
- MySQL 8.x
- Lombok
- Maven

## Features Overview

This project demonstrates six key interview-focused implementations:

### 1. Event-Driven Notification Center (Template Method Pattern)
- Centralized notification handling for order events
- Supports email, SMS, push notifications via configurable channels
- Uses Spring Events for loose coupling

### 2. Webhook + REST API Tax Rate Integration
- External tax rate synchronization via Webhook callbacks
- Fallback REST API for manual rate fetching
- Signature-based webhook security validation
- Local caching for rate limit protection

### 3. Strategy Pattern Price Calculator
- Extensible calculation logic per product category
- Electronics: base price + 5% handling + tax
- Food: base price + freshness fee + tax
- Clothing: base price + seasonal adjustment + tax
- Easy to add new calculation strategies

### 4. API Rate Limiting
- Sliding window counter algorithm
- Configurable limits per user/IP
- Returns 429 Too Many Requests with Retry-After header
- In-memory implementation (Redis-ready interface)

### 5. Hierarchical Custom Exception Handling
- Type-safe error codes with ErrorCode enum
- Structured ErrorResponse format
- Global exception handler with consistent responses
- Specific exception types: ResourceNotFoundException, ValidationException, etc.

### 6. Scheduled Data Export with Checkpoint
- Cron-based scheduled export every 30 minutes
- Checkpoint mechanism for incremental exports
- Retry logic with exponential backoff
- External service integration patterns

## Project Structure
```
src/main/java/com/interview/api/
|-- InterviewApiApplication.java
|-- config/
|-- controller/
|-- service/
|   `-- impl/
|-- repository/
|-- entity/
|-- dto/
|   |-- request/
|   `-- response/
|-- exception/
|   |-- base/                 # BaseApiException
|   |-- code/                 # ErrorCode enum
|   |-- handler/              # GlobalExceptionHandler
|   |-- response/             # ErrorResponse, FieldError
|   `-- types/                # Specific exceptions
|-- notification/             # Event-driven notifications
|   |-- channel/              # Email, SMS, Push channels
|   |-- event/                # Order events
|   `-- handler/              # Event listeners
|-- calculator/               # Strategy Pattern
|   |-- dto/                  # PriceBreakdown
|   |-- factory/              # PriceCalculatorFactory
|   |-- service/              # PriceCalculationService
|   `-- strategy/             # Calculator implementations
|-- ratelimit/                # Rate limiting
|   |-- algorithm/            # Sliding window implementations
|   |-- annotation/           # @RateLimit annotation
|   |-- aspect/               # AOP aspect
|   |-- config/               # Configuration
|   |-- dto/                  # Response DTOs
|   |-- interceptor/          # HTTP interceptor
|   |-- resolver/             # Key resolvers
|   `-- service/              # Rate limit service
|-- taxrate/                  # Webhook integration
|   |-- cache/                # Local caching
|   |-- client/               # External API client
|   |-- config/               # Configuration
|   |-- controller/           # Webhook endpoint
|   |-- dto/                  # Request/Response
|   |-- scheduler/            # Sync scheduler
|   `-- service/              # Tax rate service
`-- export/                   # Scheduled export
    |-- checkpoint/           # Progress tracking
    |-- config/               # Quartz configuration
    |-- job/                  # Export job
    `-- service/              # Export service
```

## Database Schema (ER Diagram)

| Table | Fields |
|-------|--------|
| **users** | user_id (PK), username, created_at, updated_at |
| **product_category** | category_id (PK), category_name, tax_rate |
| **product** | product_id (PK), product_category_id (FK), product_name, unit_price |
| **orders** | order_id (PK), user_id (FK), product_id (FK), order_amount, status |

## API Endpoints

### Product APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/Product/{product_id}` | Get product by ID |
| GET | `/api/Product` | Get all products |
| GET | `/api/Product/category/{category_id}` | Get products by category |

### Order APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/Order` | Create a new order |
| PATCH | `/api/Order/{order_id}` | Update an order |
| DELETE | `/api/Order/{order_id}` | Delete an order |
| GET | `/api/Order/{userId}` | Get user's orders with totalCost |

### User APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| DELETE | `/api/User/{userId}` | Delete user and all their orders |

### Tax Rate APIs
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/webhook/tax-rate` | Webhook callback for tax rate updates |
| GET | `/api/tax-rate/{category}` | Get current tax rate for category |

## Total Cost Calculation (Strategy Pattern)

Each product category can have its own pricing strategy:

```
Electronics: totalCost = (unitPrice * amount + handling_fee) * (1 + tax_rate)
Food:        totalCost = (unitPrice * amount + freshness_fee) * (1 + tax_rate)
Clothing:    totalCost = (unitPrice * amount * seasonal_factor) * (1 + tax_rate)
Default:     totalCost = unitPrice * amount * (1 + tax_rate)
```

## Rate Limiting

Requests exceeding the rate limit receive:
```http
HTTP/1.1 429 Too Many Requests
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 0
X-RateLimit-Reset: 1706234567
Retry-After: 45
```

## Getting Started

### Prerequisites
- JDK 17+
- Maven 3.8+
- MySQL 8.x

### Database Setup
```sql
CREATE DATABASE interview_db;
```

### Configuration
Update `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/interview_db
    username: root
    password: 123456
```

### Run Application
```bash
# Development mode (with sample data)
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production mode
mvn spring-boot:run
```

### Build
```bash
mvn clean package
java -jar target/interview-api-demo-1.0.0.jar
```

### Run Tests
```bash
mvn test
```

## Design Patterns Used

| Pattern | Usage |
|---------|-------|
| **Strategy** | Price calculation per category |
| **Template Method** | Notification channel handling |
| **Factory** | Price calculator creation |
| **Observer** | Event-driven notifications |
| **Decorator** | Rate limiting interceptor |
| **Builder** | DTO construction |

## Author

陳彥彤 YC (Bob Chen) ｜ [bobchen184@gmail.com](mailto:bobchen184@gmail.com)
