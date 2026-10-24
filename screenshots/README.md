# 📸 Visual Showcase & Application Screenshots

A visual walkthrough of the **E-Commerce Java Backend** platform in action, showcasing both the **Customer Storefront Experience** and the **Back-Office Administration & Logistics Suite**.

---

## 📑 Table of Contents
- [🛍️ Customer Storefront Experience](#️-customer-storefront-experience)
  - [1. Storefront Home Page](#1-storefront-home-page)
  - [2. Customer Authentication & Registration](#2-customer-authentication--registration)
  - [3. Product Details & Customer Reviews](#3-product-details--customer-reviews)
  - [4. Checkout & Order Processing](#4-checkout--order-processing)
  - [5. Order History & Tracking](#5-order-history--tracking)
- [🛡️ Administration & Management Suite](#️-administration--management-suite)
  - [6. Admin & Staff Authentication](#6-admin--staff-authentication)
  - [7. Supervisor Analytics Dashboard](#7-supervisor-analytics-dashboard)
  - [8. Product Catalog Management](#8-product-catalog-management)
  - [9. Category Management](#9-category-management)
  - [10. Customer Review Moderation](#10-customer-review-moderation)
  - [11. Employee Administration & Directory](#11-employee-administration--directory)
  - [12. Operational Expense Tracking](#12-operational-expense-tracking)
- [🚚 Warehouse & Delivery Operations](#-warehouse--delivery-operations)
  - [13. Package Preparation Station (Privacy Masking)](#13-package-preparation-station-privacy-masking)
  - [14. Delivery Logistics & Dispatch](#14-delivery-logistics--dispatch)

---

## 🛍️ Customer Storefront Experience

### 1. Storefront Home Page
The public e-commerce storefront powered by Spring Boot REST APIs with cached catalog delivery, category filtering, real-time cart counts, and search.

![Storefront Home Page](<USER - Home Page.png>)

---

### 2. Customer Authentication & Registration
Customer onboarding and secure access powered by Spring Security, BCrypt hashing, and stateless JWT tokens.

#### Create Account & Registration
![Customer Registration](<USER - Create Account & Sign in page.png>)

#### Customer Login
![Customer Login](<USER  - Login.png>)

---

### 3. Product Details & Customer Reviews
Single product view displaying real-time stock availability, category metadata, customer star-ratings, and an interactive review submission form.

![Product Details and Reviews](<USER - Product page & review Add View.png>)

---

### 4. Checkout & Order Processing
Transactional multi-item checkout workflow with shipping address capture, payment method selection (Cash on Delivery or Online Payment), and automated stock validation.

#### Checkout & Shipping Details
![Order Page and Checkout](<USER - Order Page & Checkout.png>)

#### Order Line Items Breakdown
![Order Items Summary](<USER - Order items.png>)

---

### 5. Order History & Tracking
Customer dashboard displaying order confirmation, shipping status, tracking ID, and delivery status progression (`PROCESSING` &rarr; `SHIPPING` &rarr; `DELIVERED`).

![Order Tracking](<USER - Order Check.png>)

---

## 🛡️ Administration & Management Suite

### 6. Admin & Staff Authentication
Dedicated login portal for internal enterprise personnel (`SUPERVISOR`, `MANAGER`, `PACKAGEWORKERS`, `DELIVERYWORKERS`, `ACCOUNTANT`).

![Admin Portal Login](<ADMIN - login.png>)

---

### 7. Supervisor Analytics Dashboard
Comprehensive operational metrics overview showing real-time counts for Active Users, Employees, Product Inventory, Total Income, Pending Shipments, and Placed Orders.

![Supervisor Dashboard](<ADMIN - dashboard.png>)

---

### 8. Product Catalog Management
Full administrative control over product records, pricing, inventory stock replenishment, and multi-part image uploads.

#### Active Product Catalog Directory
![Admin Product Catalog](<ADMIN - Product Page View.png>)

#### Add New Product Form
![Create Product](<ADMIN - new Products page.png>)

---

### 9. Category Management
Category administration allowing supervisors to organize products into distinct departments with instant cache invalidation upon updates.

![Category Management](<ADMIN - Category Management.png>)

---

### 10. Customer Review Moderation
Administrative review governance panel allowing staff to inspect customer feedback, star ratings, and execute batch removals.

![Review Moderation](<ADMIN - Review Management.png>)

---

### 11. Employee Administration & Directory
Staff directory for managing personnel across all departments, assigning granular security roles, and editing employee profiles.

![Employee Administration Directory](<ADMIN - Employee Administration , Active Personnel Directory.png>)

---

### 12. Operational Expense Tracking
Financial recording and tracking module allowing accountants and supervisors to audit business expenditures by category and payment method.

#### Expense Records Table
![Expense Tracker](<ADMIN - Expense Tracker.png>)

#### Edit / Add Expense Modal
![Expense Edit Box](<ADMIN - Expense Tracker Edit box.png>)

---

## 🚚 Warehouse & Delivery Operations

### 13. Package Preparation Station (Privacy Masking)
Warehouse order processing queue designed with **Customer PII Data Masking** — customer names and phone numbers are automatically masked (`x****`) to protect customer privacy during packing.

![Package Preparation Station](<ADMIN - Package Preparation Station.png>)

---

### 14. Delivery Logistics & Dispatch
Logistics workstation for delivery personnel to inspect shipping destinations, update order transit statuses, and confirm final deliveries.

![Delivery Dispatch Station](<ADMIN - Delivery Man.png>)

---

*All screenshots reflect live application UI integrated with the **E-Commerce Java Backend REST API**.*
