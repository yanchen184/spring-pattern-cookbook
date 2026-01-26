# Interview API Demo

A Spring Boot application demonstrating various design patterns and best practices for building enterprise-grade REST APIs.

## Version
**1.0.0**

## Tech Stack
- Java 17
- Spring Boot 3.2.5
- Spring Data JPA
- MySQL 8.x
- Lombok
- Maven

## Project Structure
```
src/main/java/com/interview/api/
├── InterviewApiApplication.java    # Main application entry
├── config/                         # Configuration classes
├── controller/                     # REST controllers
├── service/                        # Business logic interfaces
│   └── impl/                       # Service implementations
├── repository/                     # Data access layer
├── entity/                         # JPA entities
├── dto/
│   ├── request/                    # Request DTOs
│   └── response/                   # Response DTOs
├── exception/                      # Custom exceptions
└── util/                          # Utility classes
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

## Total Cost Calculation
```
totalCost = order_amount x unit_price x (1 + tax_rate)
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
    password: your_password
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

## Feature Branches (Interview Design Questions)

1. **feature/notification-center** - Event-Driven notification/email center (Template Method Pattern)
2. **feature/tax-rate-webhook** - Webhook + REST API tax rate integration
3. **feature/strategy-calculator** - Strategy Pattern for extensible calculations
4. **feature/rate-limiting** - API rate limiting (5000 requests/hour per user)
5. **feature/custom-exceptions** - Hierarchical custom exception handling
6. **feature/scheduled-data-export** - Scheduled data transfer every 30 minutes

## Author
Interview API Demo Project
