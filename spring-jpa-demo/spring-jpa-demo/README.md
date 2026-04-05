# Spring Data JPA Demo
### Complete guide: CRUD · Derived Queries · @Query · Named Queries · Dynamic/Criteria Queries

---

## Quick Start

```bash
# 1. Clone / unzip the project
cd spring-jpa-demo

# 2. Run
./mvnw spring-boot:run        # Linux / Mac
mvnw.cmd spring-boot:run      # Windows

# 3. App starts at http://localhost:8080
# 4. H2 Console: http://localhost:8080/h2-console
#    JDBC URL : jdbc:h2:mem:jpadb
#    User     : sa  | Password: (empty)
```

---

## Project Structure

```
src/main/java/com/demo/springjpa/
├── SpringJpaDemoApplication.java       ← Entry point
├── entity/
│   └── Product.java                    ← @Entity + @NamedQuery / @NamedQueries
├── repository/
│   ├── ProductRepository.java          ← JpaRepository + all query styles
│   └── ProductSpecification.java       ← Criteria API / dynamic queries
├── service/
│   └── ProductService.java             ← Business logic, ties everything together
├── controller/
│   ├── ProductController.java          ← REST API
│   └── GlobalExceptionHandler.java     ← Error handling
└── dto/
    ├── ProductDTO.java
    └── ProductSearchCriteria.java       ← Filter params for dynamic search
```

---

## Topics Covered

| # | Topic | Where |
|---|-------|-------|
| 1 | **Basic CRUD** – `save`, `findById`, `findAll`, `deleteById` | `ProductService` §1 |
| 2 | **JpaRepository built-ins** – paging, sorting, `count`, `existsById` | `ProductRepository` (inherited) |
| 3 | **Derived query methods** – `findBy`, `countBy`, `existsBy`, `deleteBy`, `findTop`, `findFirst`, `OrderBy`, `Containing`, `Between`, `And`, `Or` | `ProductRepository` §B |
| 4 | **@Query (JPQL)** – positional & named params, projections, aggregates | `ProductRepository` §C |
| 5 | **@Query (Native SQL)** – `nativeQuery = true`, pagination with `countQuery` | `ProductRepository` §D |
| 6 | **@NamedQuery / @NamedQueries** – pre-compiled JPQL on the entity | `Product.java`, `ProductRepository` §E |
| 7 | **@Modifying** – bulk UPDATE / DELETE | `ProductRepository` §F |
| 8 | **Dynamic queries (Specification / Criteria API)** – composable predicates | `ProductSpecification.java`, `ProductService` §5 |

---

## API Reference

### CRUD

| Method | URL | Description |
|--------|-----|-------------|
| POST   | `/api/products` | Create product |
| GET    | `/api/products/{id}` | Get by ID |
| GET    | `/api/products?page=0&size=10&sortBy=price&direction=asc` | Paginated list |
| PUT    | `/api/products/{id}` | Full update |
| PATCH  | `/api/products/{id}` | Partial update |
| DELETE | `/api/products/{id}` | Delete by ID |

### Derived Query Methods

| Method | URL | Description |
|--------|-----|-------------|
| GET    | `/api/products/by-category/{category}` | findByCategory |
| GET    | `/api/products/search?keyword=laptop` | findByNameContainingIgnoreCase |
| GET    | `/api/products/active` | findByActiveTrue |
| GET    | `/api/products/inactive` | findByActiveFalse |
| GET    | `/api/products/price-range?min=10&max=200` | findByPriceBetween |
| GET    | `/api/products/top3-expensive` | findTop3ByActiveTrueOrderByPriceDesc |
| GET    | `/api/products/count-by-category/{category}` | countByCategory |
| GET    | `/api/products/by-category/{category}/paged?page=0&size=3` | Paged by category |

### @Query (JPQL & Native)

| Method | URL | Description |
|--------|-----|-------------|
| GET    | `/api/products/jpql-search?keyword=desk` | @Query JPQL search |
| GET    | `/api/products/price-range?min=50&max=300` | @Query price range |
| GET    | `/api/products/avg-price-by-category` | @Query aggregate |
| GET    | `/api/products/name-price/{category}` | @Query projection |
| GET    | `/api/products/low-stock?threshold=20` | @Query native SQL |

### Named Queries

| Method | URL | Description |
|--------|-----|-------------|
| GET    | `/api/products/named/by-category/{category}` | @NamedQuery (case-insensitive) |
| GET    | `/api/products/named/under-price?maxPrice=100` | @NamedQuery (active + price) |
| PATCH  | `/api/products/{id}/stock?quantity=50` | @NamedQuery UPDATE |

### Dynamic Queries (Specification)

| Method | URL | Body | Description |
|--------|-----|------|-------------|
| POST   | `/api/products/dynamic-search` | JSON criteria | Criteria API search |
| POST   | `/api/products/dynamic-search/paged?page=0&size=5` | JSON criteria | Criteria API + paging |

**Example body** (all fields optional – omit to ignore):
```json
{
  "name": "keyboard",
  "category": "Electronics",
  "minPrice": 20,
  "maxPrice": 500,
  "active": true,
  "inStock": true,
  "lowStockThreshold": 30
}
```

### Bulk / @Modifying

| Method | URL | Description |
|--------|-----|-------------|
| POST   | `/api/products/increase-price/{category}?pct=10` | Bulk price increase |
| POST   | `/api/products/deactivate-out-of-stock` | Deactivate zero-stock items |
| DELETE | `/api/products/inactive-all` | Delete all inactive products |

---

## Sample Requests (curl)

```bash
# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Mechanical Pencil","category":"Stationery","price":12.99,"stockQuantity":500,"active":true}'

# Dynamic search – active Electronics under $200
curl -X POST http://localhost:8080/api/products/dynamic-search \
  -H "Content-Type: application/json" \
  -d '{"category":"Electronics","maxPrice":200,"active":true,"inStock":true}'

# Named query – active products under $60
curl "http://localhost:8080/api/products/named/under-price?maxPrice=60"

# Bulk price increase for Books by 5%
curl -X POST "http://localhost:8080/api/products/increase-price/Books?pct=5"
```

---

## Running Tests

```bash
./mvnw test
```

Tests cover all 8 topic areas and run entirely in-memory (no external DB needed).

---

## Switching to MySQL / PostgreSQL

1. Replace the H2 dependency in `pom.xml` with your driver, e.g.:
   ```xml
   <dependency>
       <groupId>com.mysql</groupId>
       <artifactId>mysql-connector-j</artifactId>
   </dependency>
   ```
2. Update `application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/jpadb
   spring.datasource.username=root
   spring.datasource.password=secret
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
   ```
