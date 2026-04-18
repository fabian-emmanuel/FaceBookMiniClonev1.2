# Facebook Mini Clone v1.2

A small Facebook-style social feed built with Spring Boot, Thymeleaf, and PostgreSQL. Users can sign up, log in, and create, edit, delete, and like posts and comments.

## Tech stack

- Java 21 (LTS)
- Spring Boot 3.5
- Spring Security 6 (password hashing + CSRF)
- Spring Data JPA / Hibernate
- Thymeleaf
- PostgreSQL (runtime), H2 (tests)
- Lombok
- JUnit 5 + Mockito

## Running locally

### Prerequisites
- JDK 21
- Maven 3.9+
- PostgreSQL 14+

### Configuration

Database credentials and JPA settings are read from environment variables with sensible defaults for local development:

| Variable | Default |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/facebook_v_1_2` |
| `SPRING_DATASOURCE_USERNAME` | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | *(empty)* |
| `SPRING_JPA_DDL_AUTO` | `update` |
| `SPRING_JPA_SHOW_SQL` | `false` |

Create the database:

```sql
CREATE DATABASE facebook_v_1_2;
```

### Run

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080/`.

### Test

```bash
./mvnw test
```

## Project layout

```
src/main/java/com/codewithfibbee/facebookminiclone_v_1_2
├── Application.java
├── config/          # Spring Security + password encoder
├── controllers/     # Web controllers (Thymeleaf)
├── dto/             # Request DTOs (LoginDto)
├── exception/       # Custom exceptions + @ControllerAdvice
├── models/          # JPA entities (User, Post, Comment, Likes*)
├── repositories/    # Spring Data JPA repositories
└── services/        # Service interfaces + implementations
```

## Security notes

- Passwords are hashed with BCrypt before persistence.
- CSRF protection is enabled via Spring Security (tokens auto-rendered by Thymeleaf on POST forms).
- Ownership of posts and comments is enforced at the service layer; mutations by non-owners throw `UnauthorizedException`.
- Bean validation (`jakarta.validation`) is applied on DTOs and entities.
