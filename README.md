# 🛍️ E-Commerce Platform REST API

[![Java](https://img.shields.io/badge/Java-17%20%7C%2021-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![JWT](https://img.shields.io/badge/JWT-JJWT_0.12.6-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Swagger](https://img.shields.io/badge/OpenAPI-Swagger_UI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](https://swagger.io/)

A full-featured, secure, and scalable **E-Commerce Backend REST API** built with **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, **PostgreSQL**, and **Spring Cache**.

The platform provides complete domain management for online retail operations: public storefront browsing, customer shopping carts, checkout and payment reconciliation, role-based order fulfillment pipelines, staff auditing, operational expense tracking, and supervisor analytics dashboards.

---

## 📑 Table of Contents
- [Key Features](#-key-features)
- [Role-Based Access Control (RBAC)](#-role-based-access-control-rbac)
- [System Architecture & Database Schema](#-system-architecture--database-schema)
- [Tech Stack](#-tech-stack)
- [API Endpoints Reference](#-api-endpoints-reference)
- [Getting Started](#-getting-started)
  - [Prerequisites](#prerequisites)
  - [Database Setup](#database-setup)
  - [Configuration](#configuration)
  - [Build and Run](#build-and-run)
- [Caching Strategy](#-caching-strategy)
- [Showcase & Screenshots Gallery](screenshots/README.md)

---

## 🚀 Key Features

### 🔐 1. Authentication & Session Security
- Stateless JWT-based authentication using HTTP-only cookies and Bearer tokens.
- Persistent Refresh Token management with database-backed expiration tracking and revocation/blacklist checks.
- Granular Method Security (`@PreAuthorize`) enforcing strict Role-Based Access Control across all business tiers.

### 📦 2. Product Catalog & Inventory
- Multi-category product listing with search and attribute filters (brand, color, size, availability).
- Image binary upload and delivery via optimized byte streaming with HTTP browser caching headers (`Cache-Control`).
- Stock tracking and batch increment adjustments (`/add-stock`) with automatic catalog status updates.

### 🛒 3. Shopping Cart Management
- Persistent per-user shopping cart sessions.
- Dynamic cart merging with realtime pricing and quantity recalculations.
- Instant item modification and batch removal upon order checkout.

### 🚚 4. Orders, Fulfillment & Delivery Pipeline
- Transactional checkout processing with inventory validation and automatic stock deduction.
- Simulated payment reconciliation with support for Cash-on-Delivery (COD) and Online transactions.
- Worker privacy masking: Delivery and packaging staff receive masked customer phone numbers and names (`x****`) to protect PII.
- Multi-stage order status progression: `PROCESSING` &rarr; `SHIPPING` &rarr; `DELIVERED`.

### ⭐ 5. Reviews & Ratings
- Customer star-rating system (1 to 5 stars) and textual reviews.
- Automatic review count and score aggregation for products.
- Supervisory batch moderation and review removal endpoints.

### 📊 6. Analytics & Financial Management
- **Supervisor Dashboard**: High-level aggregation metrics (Total Customers, Staff Counts, Total Income, Active Orders, Pending Shipments).
- **Accountant Dashboard**: Multi-month financial reporting and revenue trend analytics.
- **Expense Auditing**: Internal operational expense records categorized by department and payment method.

---

## 👥 Role-Based Access Control (RBAC)

The system defines 6 specialized user roles:

| Role | Target Area | Permissions |
| :--- | :--- | :--- |
| **`CUSTOMERS`** | Storefront & Orders | Browse products, manage personal cart, place orders, submit reviews, track order status. |
| **`SUPERVISOR`** | Management & Administration | Full administrative oversight, employee CRUD, category management, review moderation, overview metrics, manual cache invalidation. |
| **`MANAGER`** | Store Operations | Product catalog creation/editing, inventory stock replenishment, review management. |
| **`PACKAGEWORKERS`**| Warehouse & Packing | Access processing order queues with masked PII, transition status to shipping. |
| **`DELIVERYWORKERS`**| Delivery & Logistics | Access shipping order details, view delivery addresses, mark orders as delivered. |
| **`ACCOUNTANT`** | Finance & Auditing | Manage operational expenses, access financial dashboards, track monthly revenue. |

---

## 🗄️ System Architecture & Database Schema

```mermaid
erDiagram
    users {
        bigint id PK
        varchar username
        varchar password
        varchar email UK
        varchar phone
        varchar address
        varchar role
        varchar position
    }

    carts {
        bigint id PK
        bigint user_id FK "UK"
        timestamp created_at
    }

    cart_items {
        bigint id PK
        bigint cart_id FK
        bigint product_id FK
        integer quantity
    }

    categories {
        bigint id PK
        varchar name UK
    }

    products {
        bigint id PK
        varchar name
        double price
        varchar brand
        text description
        bytea image_data
        varchar image_name
        varchar content_type
        integer stock
        varchar color
        varchar size
        boolean available
        bigint category_id FK
    }

    orders {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar phone
        varchar email
        double amount
        varchar address
        varchar city
        varchar state
        double shipping_cost
        timestamp date
        varchar status
    }

    order_items {
        bigint id PK
        bigint order_id FK
        bigint product_id FK
        integer quantity
        double price_at_purchase
    }

    payments {
        bigint id PK
        bigint order_id FK "UK"
        varchar transaction_id UK
        varchar payment_status
        varchar payment_method
        double amount
        timestamp date
    }

    reviews {
        bigint id PK
        bigint product_id FK
        bigint user_id FK
        text review_text
        integer star_rating
        timestamp created_at
        timestamp updated_at
    }

    expense_records {
        bigint id PK
        varchar title
        varchar description
        double amount
        varchar category
        varchar payment_method
        timestamp expense_date
        varchar recorded_by
        timestamp created_at
        timestamp updated_at
    }

    refresh_tokens {
        bigint id PK
        varchar token UK
        varchar username
        timestamp expiry_date
        boolean revoked
    }

    users ||--|| carts : "owns (1:1)"
    users ||--o{ orders : "places (1:N)"
    users ||--o{ reviews : "authors (1:N)"
    carts ||--o{ cart_items : "contains (1:N)"
    products ||--o{ cart_items : "referenced_by (1:N)"
    categories ||--o{ products : "classifies (1:N)"
    products ||--o{ reviews : "receives (1:N)"
    products ||--o{ order_items : "purchased_in (1:N)"
    orders ||--o{ order_items : "composed_of (1:N)"
    orders ||--|| payments : "settled_with (1:1)"
```

---

## 🛠️ Tech Stack

- **Backend Framework**: Spring Boot 4.x / Java 17+
- **Security & Tokens**: Spring Security, JJWT (`jjwt-api`, `jjwt-impl`, `jjwt-jackson` 0.12.6), BCrypt
- **ORM & Data**: Spring Data JPA, Hibernate ORM
- **Database**: PostgreSQL
- **Caching**: Spring Cache Abstraction (`ConcurrentMapCacheManager`)
- **API Documentation**: SpringDoc OpenAPI / Swagger UI
- **Build Tool**: Apache Maven (`mvnw` wrapper included)
- **Utilities**: Project Lombok, Jackson

---

## 📡 API Endpoints Reference

### 🔑 Authentication (`/auth`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/signup` | Public | Register new customer account |
| `POST` | `/auth/login` | Public | Authenticate user & return JWT token |
| `POST` | `/auth/refresh` | Public | Exchange refresh token for fresh access token |

### 🏷️ Products & Categories (`/api`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/products/` | Public / Customer | Fetch all products (enriched with user cart if logged in) |
| `GET` | `/api/products/{id}` | Public | Retrieve single product details |
| `GET` | `/api/products/{id}/productimage` | Public | Stream product image bytes with caching headers |
| `POST` | `/api/products` | `SUPERVISOR`, `MANAGER` | Add product with multipart image file |
| `PUT` | `/api/products/{id}` | `SUPERVISOR`, `MANAGER` | Update existing product details and image |
| `PATCH`| `/api/products/{id}/add-stock` | `SUPERVISOR`, `MANAGER` | Increment inventory quantity |
| `DELETE`| `/api/products/{id}` | `SUPERVISOR` | Remove product and cascade associated records |
| `GET` | `/api/category/` | Public / Customer | List all product categories |
| `POST` | `/api/category/` | `SUPERVISOR` | Create a new category |
| `PUT` | `/api/category/{id}` | `SUPERVISOR` | Rename category |

### 🛒 Customer Cart & Orders (`/api/user`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/user/cart` | `CUSTOMERS` | Fetch active shopping cart contents |
| `POST` | `/api/user/cart/add` | `CUSTOMERS` | Add item and quantity to cart |
| `PUT` | `/api/user/cart/item/{itemId}/{qty}` | `CUSTOMERS` | Update quantity of a cart item |
| `DELETE`| `/api/user/cart/items/{itemId}` | `CUSTOMERS` | Remove item from cart |
| `POST` | `/api/user/order` | `CUSTOMERS` | Place checkout order from cart |
| `GET` | `/api/user/order` | `CUSTOMERS` | View personal order history |
| `GET` | `/api/user/orderuserdetails` | `CUSTOMERS` | Fetch profile details for checkout prefill |

### 🚚 Delivery & Packaging Operations (`/api/delivery`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/delivery/processing` | `PACKAGEWORKERS` | View processing orders with masked PII |
| `PATCH`| `/api/delivery/status/{id}` | `PACKAGEWORKERS`, `DELIVERYWORKERS` | Update status (`SHIPPING`, `DELIVERED`) |
| `GET` | `/api/delivery/order/{id}` | `DELIVERYWORKERS` | Fetch delivery address details for dispatch |

### ⭐ Reviews (`/api/reviews`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/reviews` | `CUSTOMERS` | Submit a product review and star rating |
| `GET` | `/api/reviews/product/{productId}` | Public | Get paginated reviews for a product |
| `GET` | `/api/reviews/products` | `SUPERVISOR`, `MANAGER` | Search and filter all reviews |
| `DELETE`| `/api/reviews/{reviewId}` | `CUSTOMERS`, Staff | Delete individual review |
| `DELETE`| `/api/reviews/batch` | `SUPERVISOR`, `MANAGER` | Batch delete reviews by IDs |

### 💼 Staff & Management (`/api`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard` | `SUPERVISOR` | High-level system overview analytics |
| `GET` | `/api/employee/` | `SUPERVISOR` | List all staff members and positions |
| `POST` | `/api/employee/` | `SUPERVISOR` | Register new employee |
| `PUT` | `/api/employee/{id}` | `SUPERVISOR` | Update employee information |
| `GET` | `/api/expenses/` | `ACCOUNTANT`, `SUPERVISOR` | List recorded operational expenses |
| `POST` | `/api/expenses/` | `ACCOUNTANT`, `SUPERVISOR` | Record new operational expense |
| `PUT` | `/api/expenses/{id}` | `ACCOUNTANT`, `SUPERVISOR` | Modify expense entry |
| `DELETE`| `/api/expenses/{id}` | `ACCOUNTANT`, `SUPERVISOR` | Remove expense entry |
| `GET` | `/api/account/dashboard` | `ACCOUNTANT`, `SUPERVISOR` | Financial overview and monthly revenue |

### ⚡ Cache Administration (`/api/cache`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/cache/names` | `SUPERVISOR` | List active named cache regions |
| `POST` | `/api/cache/clear` | `SUPERVISOR` | Invalidate all caches across the system |
| `POST` | `/api/cache/clear/{name}` | `SUPERVISOR` | Evict a specific cache region |

---

## 🚀 Getting Started

### Prerequisites
- **JDK 17** or **JDK 21** installed (`java -version`)
- **PostgreSQL 14+** installed and running on `localhost:5432`
- **Git**

### Database Setup
1. Start PostgreSQL on `localhost:5432` and connect via `psql` or pgAdmin.
2. Create the database:
   ```sql
   CREATE DATABASE ecommerce_db;
   ```
3. Restore the included database backup from `database/DB - E-COMMERCE ENTERPRISE PLATFORM.sql`:
   - **Using pgAdmin**: Right-click `ecommerce_db` &rarr; **Restore...** (or open Query Tool if plain SQL) and select `database/DB - E-COMMERCE ENTERPRISE PLATFORM.sql`.
   - **Using CLI**:
     ```bash
     pg_restore -U postgres -d ecommerce_db "database/DB - E-COMMERCE ENTERPRISE PLATFORM.sql"
     ```
     *(If your PostgreSQL client treats it as plain SQL, use `psql -U postgres -d ecommerce_db -f "database/DB - E-COMMERCE ENTERPRISE PLATFORM.sql"` instead.)*
4. Confirm the database credentials match `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce_db
   spring.datasource.username=postgres
   spring.datasource.password=123
   ```

### Build and Run

1. **Clone the repository**:
   ```bash
   git clone https://github.com/chotaliya-yash/ecommerce-enterprise-backend.git
   cd ecommerce-enterprise-backend
   ```

2. **Build the application**:
   ```bash
   ./mvnw clean compile
   ```
   *(On Windows Command Prompt or PowerShell, use `.\mvnw.cmd clean compile`.)*

3. **Start the server**:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(On Windows Command Prompt or PowerShell, use `.\mvnw.cmd spring-boot:run`.)*

   Alternatively, open the backend root folder in **IntelliJ IDEA**, wait for Maven (`pom.xml`) dependencies to sync, and run the main `@SpringBootApplication` class.

4. **Verify startup**:
   The application will start on port `8080` (`http://localhost:8080/`).
   - Access Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
   - API Docs: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

### Running with Docker Compose (Optional)
A `Dockerfile` and `docker-compose.yml` are included to spin up PostgreSQL and the Spring Boot backend together:
```bash
docker compose up --build
```
Note: `docker-compose.yml` maps the backend to port `8090` (`8090:8080`) and PostgreSQL to `5433` (`5433:5432`), while the React frontend defaults to `http://localhost:8080` for API requests.

### Running with the Frontend
This backend pairs with the separate **React + Vite Frontend** repository:
1. Start PostgreSQL (`ecommerce_db`) and this Spring Boot backend on `http://localhost:8080`.
2. In the frontend folder, install dependencies (`npm ci`) and start the dev server (`npm run dev`).
3. Open `http://localhost:5173/` for the customer storefront or `http://localhost:5173/admin/login` for staff/admin access.

---

## ⚡ Caching Strategy

The backend implements an in-memory caching layer (`spring-boot-starter-cache`) configured with proactive invalidation to balance ultra-fast read responses with instant data consistency:

- **Storefront Acceleration**: Base product listings and categories are cached in-memory. Browsing requires **0 database hits**.
- **Browser-Level Caching**: Product image endpoints return `Cache-Control: max-age=86400, public, must-revalidate` to avoid re-transmitting heavy byte arrays over HTTP.
- **Proactive Eviction**:
  - Updating or deleting products evicts `products`, `products_page`, and `dashboard` caches.
  - Adding stock or placing orders refreshes inventory and order queues immediately.
  - Category and review updates clear respective dependent catalog views.
- **Cache Health**: Supervisory endpoints at `/api/cache/**` allow live monitoring and on-demand cache flushing.

---

## 📸 Showcase & Visual Demonstrations
| Customer Storefront | Supervisor Analytics Dashboard |
| :---: | :---: |
| ![Storefront Home](<screenshots/USER - Home Page.png>) | ![Supervisor Dashboard](<screenshots/ADMIN - dashboard.png>) |

| Transactional Checkout | Packaging Station (PII Masking) |
| :---: | :---: |
| ![Order Checkout](<screenshots/USER - Order Page & Checkout.png>) | ![Packaging Station](<screenshots/ADMIN - Package Preparation Station.png>) |

👉 **Explore the complete visual walkthrough across all user roles in the [Screenshots & Showcase Gallery](screenshots/README.md).**
