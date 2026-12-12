# NORTHMAN — Men's Clothing E-Commerce App

A simple men's clothing e-commerce monolith built with **Spring Boot 3 (Java 21)**, **React (Vite)**, and **Neon PostgreSQL**.

## Features

- **Authentication**: Register, sign in, and stateless JWT auth with BCrypt password hashing.
- **Catalog**: Browse 12 seeded men's clothing items across Shirts, T-Shirts, Trousers, Jackets, and Knitwear, with category filtering and price sorting.
- **Search**: Search products by name, category, color, or description.
- **Product Preview**: Dedicated product preview page with size selection, quantity stepper, and Add to Cart.
- **Cart**: Per-user persistent cart stored in Neon PostgreSQL with quantity updates and item removal.
- **Dummy Checkout & Order Confirmation**: Clicking **Pay** immediately completes the dummy payment, clears the cart, creates a confirmed order, and displays the Order Confirmed screen (plus order history at `/orders`).

## Running Locally

### 1. Backend (Spring Boot)

Database credentials are loaded from `backend/.env` (see `backend/.env.example`).

```bash
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080` and automatically creates tables and seeds the catalog in Neon PostgreSQL.

### 2. Frontend (React + Vite)

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api/*` requests to `http://localhost:8080`.

## Running Tests

```bash
cd backend
mvn test
```
