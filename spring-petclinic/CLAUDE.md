# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build and Run

Both Maven and Gradle wrappers are available. Java 17+ is required.

```bash
# Build
./mvnw clean install        # Maven
./gradlew build             # Gradle

# Run (default: H2 in-memory DB)
./mvnw spring-boot:run
./gradlew bootRun

# Run with a specific DB profile
./mvnw spring-boot:run -Dspring-boot.run.arguments='--spring.profiles.active=mysql'
./gradlew bootRun --args='--spring.profiles.active=postgres'

# Build container image
./mvnw spring-boot:build-image
```

## Tests

```bash
# All tests
./mvnw verify
./gradlew test

# Specific test class
./mvnw test -Dtest=VetControllerTests
./gradlew test --tests VetControllerTests

# Specific test method
./mvnw test -Dtest=VetControllerTests#testMethod
./gradlew test --tests VetControllerTests.testMethod
```

`MySqlIntegrationTests` and `PostgresIntegrationTests` use Testcontainers/Docker Compose and require Docker to be running.

## Linting and Formatting

```bash
# Validate format (runs automatically in Maven validate phase)
./mvnw validate

# Format code (Gradle)
./gradlew formatMain
./gradlew formatTest

# Checkstyle
./mvnw checkstyle:check
./gradlew checkstyleMain
```

Formatting follows Spring Java Format. `.editorconfig` enforces: UTF-8, LF line endings, tab indentation for Java/XML (4-space tab width), 2-space indentation for HTML/SQL.

## Database Profiles

| Profile | Database | Port |
|---------|----------|------|
| (none)  | H2 in-memory | — |
| `mysql` | MySQL 9.x | 3306 |
| `postgres` | PostgreSQL 18.x | 5432 |

Start databases via Docker Compose: `docker compose up mysql` or `docker compose up postgres`.

Credentials for both: username `petclinic`, password `petclinic`, database `petclinic`.

SQL init scripts are in `src/main/resources/db/{h2,mysql,postgres}/`.

## Architecture

The app uses classic Spring MVC layered architecture:

**Packages under `org.springframework.samples.petclinic`:**
- `model` — Abstract base entities: `BaseEntity` (id), `NamedEntity` (name), `Person` (firstName, lastName, address)
- `owner` — `Owner`, `Pet`, `PetType`, `Visit` entities + `OwnerController`, `PetController`, `VisitController`, repositories, `PetTypeFormatter`, `PetValidator`
- `vet` — `Vet`, `Specialty` entities + `VetController`, `VetRepository`; the vets list is cached via JCache/Caffeine (`@Cacheable` on `VetRepository.findAll()`)
- `system` — `CacheConfiguration`, `WebConfiguration` (locale resolver/interceptor), `WelcomeController`, `CrashController`

**Domain hierarchy:**
```
BaseEntity
  ├── NamedEntity → Specialty, PetType
  └── Person → Owner, Vet
Pet (has Owner FK, PetType FK, list of Visits)
Visit (has Pet FK)
```

**Key conventions:**
- Hibernate naming strategy: snake_case (`PhysicalNamingStrategySnakeCaseImpl`)
- DDL is managed via SQL init scripts, not Hibernate (`ddl-auto=none`)
- `open-in-view=false` (no lazy loading outside transactions)
- Batch fetch size: 16
- Thymeleaf templates are fragment-based, organized under `src/main/resources/templates/{owners,pets,vets}/`
- i18n via `src/main/resources/messages/`; switch language with `?lang=es` URL parameter

## Git Requirements

All commits must include a `Signed-off-by` DCO trailer (enforced by `.github/dco.yml`):

```bash
git commit -s -m "Your message"
```
