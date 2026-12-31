# HCL-Ecommerce-Backend

Spring Boot REST API backend using MySQL and Spring Data JPA, seeded with the 20 FakeStore products (`https://fakestoreapi.com/products`).

## Tech Stack
- Java 21
- Spring Boot 4.2.1 (Web MVC, Data JPA, Validation)
- MySQL 9
- Maven

## Setup & Run
1. Make sure MySQL is running with database `items` and credentials matching `src/main/resources/application.properties`.
2. Start the server:
   ```bash
   ./mvnw spring-boot:run
   ```
   (or `mvn spring-boot:run` on Windows)
3. On first startup, `DataLoader` seeds all 20 products from `src/main/resources/fakestore-products.json` into the `products` table.

## API Endpoints (`/products`)

### CRUD
- `GET /products` — get all products
- `GET /products/{id}` — get product by id
- `POST /products` — create a new product
- `PUT /products/{id}` — update product
- `PATCH /products/{id}` — partial update
- `DELETE /products/{id}` — delete product

### Search & Categories
- `GET /products/categories` — list distinct categories
- `GET /products/search?title=...` — exact title match
- `GET /products/search/contains?title=...` — case-insensitive title search
- `GET /products/search/category?category=...` — filter by category
- `GET /products/search/price?price=...` — exact price match
- `GET /products/search/price-range?min=...&max=...` — price range filter
- `GET /products/search/title-and-price?title=...&price=...` — title and price filter

### Pagination & Sorting
- `GET /products/page?page=0&size=5&sortBy=id&sortDir=asc`
- `GET /products/search/contains/page?title=jacket&page=0&size=2&sortBy=price&sortDir=asc`
- `GET /products/search/category/page?category=electronics&page=0&size=3&sortBy=rating.rate&sortDir=desc`

## Exception Handling
Handled globally via `GlobalExceptionHandler` returning structured JSON (`ApiErrorResponse`):
- `404 Not Found` — missing product id or unmapped route
- `400 Bad Request` — validation errors, duplicate id on POST, invalid pagination/sort params, malformed JSON, type mismatch, missing query param
- `500 Internal Server Error` — unexpected errors

## Postman Collection
Import `postman/FakeStore-Products-API.postman_collection.json` to test all endpoints.
