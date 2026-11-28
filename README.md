# PS009: Recurring Revenue & Subscription Lifecycle Management Engine

A production-ready Spring Boot microservices project for **RecurringFlex Systems**, engineered to handle recurring billing plans, user plan activations, automated renewals, lifecycle tracking (`ACTIVE`, `EXPIRED`, `CANCELLED`), and mock payment authorizations.

---

## 🏗️ 1. Microservice Identification & Architecture

| Service Name | Port | Description & Responsibilities | Key Technologies |
| :--- | :--- | :--- | :--- |
| **`discovery-server`** | `8761` | Central Netflix Eureka Service Discovery registry. All microservices automatically register here. | Spring Cloud Netflix Eureka Server |
| **`api-gateway`** | `8080` | Unified client entry point. Dynamically routes requests (`lb://...`), enforces CORS, and validates JWT tokens. | Spring Cloud Gateway, Reactive WebFlux |
| **`user-service`** | `8081` | Manages customer registration, login authentication, BCrypt password hashing, and JWT token issuance. | Spring Boot Web, Spring Data JPA, JJWT |
| **`subscription-service`**| `8082` | Core subscription engine: manages plans, activations, renewals, cancellations, automated expiry scanning, and calls `payment-service` via OpenFeign. | Spring Boot Web, Spring Data JPA, OpenFeign, Scheduling |
| **`payment-service`** | `8083` | Mock payment gateway for authorization simulation, charges, and transaction audit trails. | Spring Boot Web, Spring Data JPA |

---

## 📂 2. Project Directory Structure

```
recurringflex-subscription-engine/
│
├── pom.xml                                     # Root aggregator Maven project
├── README.md                                   # Complete guide & documentation
│
├── discovery-server/                           # Eureka Service Discovery (Port 8761)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/recurringflex/discovery/DiscoveryServerApplication.java
│       └── resources/application.properties
│
├── api-gateway/                                # Spring Cloud Gateway (Port 8080)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/recurringflex/gateway/
│       │   ├── ApiGatewayApplication.java
│       │   ├── filter/JwtAuthenticationFilter.java
│       │   ├── filter/RouteValidator.java
│       │   └── util/JwtUtil.java
│       └── resources/application.properties
│
├── user-service/                               # User & Auth Service (Port 8081)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/recurringflex/user/
│       │   ├── UserServiceApplication.java
│       │   ├── controller/AuthController.java
│       │   ├── controller/UserController.java
│       │   ├── model/User.java, Role.java
│       │   ├── repository/UserRepository.java
│       │   ├── service/UserService.java, JwtService.java
│       │   └── dto/...
│       └── resources/application.properties
│
├── subscription-service/                       # Subscription Lifecycle Engine (Port 8082)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/recurringflex/subscription/
│       │   ├── SubscriptionServiceApplication.java
│       │   ├── client/PaymentServiceClient.java (OpenFeign)
│       │   ├── controller/PlanController.java, SubscriptionController.java
│       │   ├── model/SubscriptionPlan.java, Subscription.java, SubscriptionStatus.java
│       │   ├── repository/SubscriptionPlanRepository.java, SubscriptionRepository.java
│       │   ├── service/SubscriptionService.java, SubscriptionScheduler.java
│       │   └── dto/...
│       └── resources/application.properties
│
├── payment-service/                            # Mock Payment Service (Port 8083)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/recurringflex/payment/
│       │   ├── PaymentServiceApplication.java
│       │   ├── controller/PaymentController.java
│       │   ├── model/PaymentTransaction.java, PaymentStatus.java
│       │   ├── repository/PaymentTransactionRepository.java
│       │   ├── service/PaymentService.java
│       │   └── dto/...
│       └── resources/application.properties
│
└── postman/
    └── RecurringFlex_Subscription_Engine.postman_collection.json
```

---

## ⚙️ 3. Opening Directly in Spring Tool Suite (STS) / IntelliJ / Eclipse

### In Spring Tool Suite (STS) or Eclipse:
1. Open STS / Eclipse.
2. Go to **File** $\to$ **Import...** $\to$ **Maven** $\to$ **Existing Maven Projects**.
3. In **Root Directory**, browse to:
   ```
   C:\Users\hp\.gemini\antigravity\scratch\recurringflex-subscription-engine
   ```
4. Select all 5 child projects (`discovery-server`, `api-gateway`, `user-service`, `subscription-service`, `payment-service`) and click **Finish**.
5. STS will automatically resolve dependencies and configure the project.

### In IntelliJ IDEA:
1. Open IntelliJ IDEA.
2. Click **Open** and select `C:\Users\hp\.gemini\antigravity\scratch\recurringflex-subscription-engine\pom.xml`.
3. Choose **Open as Project**.

---

## 🗄️ 4. Database Setup in `application.properties` (MySQL & pgAdmin)

Each microservice (`user-service`, `subscription-service`, `payment-service`) includes clean, toggleable database configurations in its `src/main/resources/application.properties`:

### Default: H2 In-Memory (Zero Configuration)
By default, in-memory H2 database is active so you can run the applications immediately without installing or creating databases beforehand:
- Console: `http://localhost:<PORT>/h2-console`
- JDBC URL: `jdbc:h2:mem:recurringflex_...`

### To switch to MySQL:
1. Create databases in MySQL Workbench or command line:
   ```sql
   CREATE DATABASE recurringflex_user_db;
   CREATE DATABASE recurringflex_subscription_db;
   CREATE DATABASE recurringflex_payment_db;
   ```
2. Open the respective `application.properties` and uncomment Option 2:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/recurringflex_user_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
   spring.datasource.username=root
   spring.datasource.password=root
   spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
   ```

### To switch to PostgreSQL / pgAdmin:
1. In pgAdmin, create databases:
   - `recurringflex_user_db`
   - `recurringflex_subscription_db`
   - `recurringflex_payment_db`
2. Open `application.properties` and uncomment Option 3:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/recurringflex_user_db
   spring.datasource.driver-class-name=org.postgresql.Driver
   spring.datasource.username=postgres
   spring.datasource.password=postgres
   spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
   ```

---

## 🚀 5. Recommended Startup Order

Always start the infrastructure services first:

1. **`DiscoveryServerApplication`** (`discovery-server`)
   - URL: `http://localhost:8761`
   - Access Eureka Dashboard to view registered instances.
2. **`ApiGatewayApplication`** (`api-gateway`)
   - URL: `http://localhost:8080`
   - Dynamically discovers routes and validates JWT headers.
3. **`PaymentServiceApplication`** (`payment-service`)
   - URL: `http://localhost:8083`
4. **`UserServiceApplication`** (`user-service`)
   - URL: `http://localhost:8081`
5. **`SubscriptionServiceApplication`** (`subscription-service`)
   - URL: `http://localhost:8082`

Once all services are started, refresh `http://localhost:8761` to verify all 4 client services appear under **"Instances currently registered with Eureka"**:
- `API-GATEWAY`
- `USER-SERVICE`
- `SUBSCRIPTION-SERVICE`
- `PAYMENT-SERVICE`

---

## 📮 6. Postman Testing Guide

1. Open **Postman**.
2. Click **Import** $\to$ Choose `postman/RecurringFlex_Subscription_Engine.postman_collection.json`.
3. Execute the requests in order:
   - **`Register Customer User`**: Registers new user.
   - **`Login User & Generate JWT`**: Generates JWT token and automatically saves `auth_token` into collection variables!
   - **`Get User Profile`**: Tests Gateway JWT filter authentication.
   - **`Create Monthly Pro Plan`**: Creates a plan ($49.99/mo, 30 days) and saves `plan_id`.
   - **`Activate Subscription`**: Subscribes user, automatically orchestrates Mock Payment via OpenFeign, marks subscription **`ACTIVE`**, and saves `subscription_id`.
   - **`Get Subscriptions for Current User`**: Verifies active subscription status and expiry timestamp.
   - **`Renew Subscription`**: Processes renewal charge and extends active subscription period.
   - **`Cancel Subscription`**: Transitions status to **`CANCELLED`** without disrupting user access history.
   - **`Trigger Scheduled Expiry Check`**: Evaluates automated lifecycle expiry rule engine.
   - **`Get All Payment Transactions`**: Inspects mock payment audit log.
