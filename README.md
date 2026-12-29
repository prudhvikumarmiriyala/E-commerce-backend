# Fake Store E-Commerce Backend

A RESTful e-commerce backend built with **Spring Boot 4.2.1**, **Java 21**, **Spring Data JPA**, **Hibernate**, **MySQL**, and **Jakarta Validation**.

It automatically imports all **20 original products** from [fakestoreapi.com/products](https://fakestoreapi.com/products) into MySQL (`fakestore_db`), preserving their original IDs (`1`–`20`) and product details without creating duplicates.

## Features
- Full CRUD operations (Create, Read, Full Update `PUT`, Partial Update `PATCH`, Delete)
- Search by partial title, exact title, exact price, and title + price
- Filter by category and price range
- Pagination and sorting
- Input validation and centralized global exception handling
- Layered architecture (Controller, Service, Repository, Entity, DTO, Config, Exception)
- Secure environment-variable-based database configuration (no hardcoded passwords)
- Automated unit, controller, and repository tests

## Tech Stack
- Java 21
- Spring Boot 4.2.1
- Spring Data JPA & Hibernate
- MySQL 8.0
- Jakarta Bean Validation
- Maven Wrapper
