# Ecommerce Platform

A Spring Boot–based **Ecommerce Platform** with authentication, product management, cart, orders, payments, discounts, reviews, and user management.  
Built with **Spring Boot**, **Spring Security (JWT)** and **MySQL**.

---

## Features

- **Authentication & Authorization**

  - Register and login with JWT-based authentication
  - Role-based access control (Admin/User)

- **User Management**

  - Fetch current user profile
  - Admin can fetch all users or specific users

- **Product Management**

  - Admins can create, update, delete products
  - All users can view products

- **Cart Management**

  - Add/remove products to cart
  - Clear cart
  - Fetch current user’s cart

- **Orders**

  - Place orders from cart
  - Fetch all orders by user

- **Payments**

  - Process payments for orders

- **Discounts**

  - Validate discount codes
  - Apply discount to an amount
  - Admin can create and fetch all discount codes

- **Reviews**
  - Add reviews for products
  - Fetch reviews per product

---

## Tech Stack

- **Backend:** Spring Boot, Spring MVC, Spring Data JPA, Spring Security
- **Database:** MySQL
- **Build Tool:** Maven
- **Testing:** JUnit 5, Mockito, Spring Boot Test, MockMvc
- **Logging:** SLF4J with Logback
- **Lombok** for boilerplate reduction

---

## Project Structure

```bash

src/main/java/com/shroudloaded/ecommerceplatform
├── controller/               # REST Controllers (Auth, Product, Cart, Order, Payment, Discount, Review, User)
├── entity/                   # JPA Entities (User, Product, Cart, Order, Payment, Discount, Review)
├── service/                  # Service layer (business logic)
├── repository/               # Spring Data JPA Repositories
├── util/                     # JWT utilities and helpers
├── config/                   # Custom security config
├── exception/                # Custom exception handlers
└── EcommerceApplication.java # Entry Point of application
```

---

## Setup Instructions

### Clone the repository

```bash
git clone https://github.com/advaithsshetty/ecommerce-platform.git
cd ecommerce-platform
```

### Build the project

```bash
mvn clean install
```

### Run the application

```bash
mvn spring-boot:run
```

The application will start on:
`http://localhost:8080`

---

## Authentication

- **Register:** `POST /api/auth/register`
- **Login:** `POST /api/auth/login` → returns JWT token

Use the returned token for all authenticated requests:

```bash
Authorization: Bearer <your_jwt_token>
```

---

## API Endpoints

### Auth

- `POST /api/auth/register` – Register new user
- `POST /api/auth/login` – Login and get JWT

### Users

- `GET /api/users/me` – Current logged-in user
- `GET /api/users/{id}` – Admin only
- `GET /api/users` – Admin only

### Products

- `POST /api/products` – Create (Admin)
- `PUT /api/products/{id}` – Update (Admin)
- `DELETE /api/products/{id}` – Delete (Admin)
- `GET /api/products/{id}` – Get by ID
- `GET /api/products` – List all

### Cart

- `GET /api/cart` – Get current cart
- `POST /api/cart/add/{productId}?quantity=1`
- `DELETE /api/cart/remove/{productId}`
- `DELETE /api/cart/clear`

### Orders

- `POST /api/orders/place` – Place an order
- `GET /api/orders` – Get all user’s orders

### Payments

- `POST /api/payments/order/{orderId}?method=CARD&amount=100`

### Discounts

- `GET /api/discounts/validate/{code}`
- `GET /api/discounts/apply/{code}?amount=200`
- `POST /api/discounts/create` (Admin)
- `GET /api/discounts/all` (Admin)

### Reviews

- `POST /api/reviews/product/{productId}?rating=5&comment=Great!`
- `GET /api/reviews/product/{productId}`

---

## Running Tests

Run all tests:

```bash
mvn test
```

We use:

- **JUnit 5** for unit and integration tests
- **Mockito** for mocking services
- **MockMvc** for controller tests
- **spring-security-test** for authentication/authorization testing

---

## Logging

- Authentication attempts
- User registration and login
- Discount application and validation
- Admin actions on products and discounts
- Orders and payments

Logs are managed via **SLF4J + Logback**.

---
