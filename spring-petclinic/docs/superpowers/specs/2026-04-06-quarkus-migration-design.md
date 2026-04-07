# Spring PetClinic → Quarkus Migration Design

**Date:** 2026-04-06

## Overview

Migrate the Spring PetClinic application to Quarkus while preserving all existing functionality. The original Spring app remains unchanged except for the addition of a JSON REST API. A contract test suite verifies behavioral parity between the two implementations.

---

## 1. Repository Structure

Three repositories, each with a single responsibility:

| Repository | Purpose |
|------------|---------|
| `spring-petclinic` | Existing app — add JSON REST API only, no other changes |
| `spring-petclinic-quarkus` | New Quarkus rewrite |
| `spring-petclinic-tests` | REST-assured contract tests |

**Migration workflow:**
1. Add JSON REST API to `spring-petclinic`
2. Write contract tests in `spring-petclinic-tests` — all pass against Spring app (baseline)
3. Build `spring-petclinic-quarkus` until the same contract tests pass (migration complete)

---

## 2. JSON REST API Contract

All endpoints use the `/api/` prefix to avoid conflicts with existing Spring MVC routes. Both the Spring and Quarkus apps implement this contract identically.

### Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/owners?lastName=&page=1` | Search/list owners (paginated, 5 per page) |
| `GET` | `/api/owners/{id}` | Get owner with all pets and visits |
| `POST` | `/api/owners` | Create owner |
| `PUT` | `/api/owners/{id}` | Update owner |
| `POST` | `/api/owners/{ownerId}/pets` | Add pet to owner |
| `PUT` | `/api/owners/{ownerId}/pets/{petId}` | Update pet |
| `POST` | `/api/owners/{ownerId}/pets/{petId}/visits` | Add visit to pet |
| `GET` | `/api/vets` | List all vets with specialties |
| `GET` | `/api/pettypes` | List all pet types |

### Response Shapes

**Paginated owner list** (`GET /api/owners`):
```json
{
  "content": [
    { "id": 1, "firstName": "George", "lastName": "Franklin",
      "address": "110 W. Liberty St.", "city": "Madison", "telephone": "6085551023" }
  ],
  "currentPage": 1,
  "totalPages": 3,
  "totalItems": 13
}
```

**Owner detail** (`GET /api/owners/{id}`):
```json
{
  "id": 1,
  "firstName": "George",
  "lastName": "Franklin",
  "address": "110 W. Liberty St.",
  "city": "Madison",
  "telephone": "6085551023",
  "pets": [
    {
      "id": 1,
      "name": "Leo",
      "birthDate": "2010-09-07",
      "type": { "id": 1, "name": "cat" },
      "visits": [
        { "id": 1, "date": "2023-01-01", "description": "annual checkup" }
      ]
    }
  ]
}
```

**Create/update owner request body** (`POST/PUT /api/owners`):
```json
{
  "firstName": "George",
  "lastName": "Franklin",
  "address": "110 W. Liberty St.",
  "city": "Madison",
  "telephone": "6085551023"
}
```

**Add pet request body** (`POST /api/owners/{ownerId}/pets`):
```json
{
  "name": "Leo",
  "birthDate": "2010-09-07",
  "typeId": 1
}
```

**Update pet request body** (`PUT /api/owners/{ownerId}/pets/{petId}`):
```json
{
  "name": "Leo",
  "birthDate": "2010-09-07",
  "typeId": 1
}
```

**Add visit request body** (`POST /api/owners/{ownerId}/pets/{petId}/visits`):
```json
{
  "date": "2023-01-01",
  "description": "annual checkup"
}
```

**Vet list** (`GET /api/vets`):
```json
[
  {
    "id": 1,
    "firstName": "James",
    "lastName": "Carter",
    "specialties": [{ "id": 1, "name": "radiology" }]
  }
]
```

**Pet types list** (`GET /api/pettypes`):
```json
[
  { "id": 1, "name": "cat" },
  { "id": 2, "name": "dog" }
]
```

### Pagination

- `page` is 1-based (page=1 is the first page), matching the original app
- Omitting `lastName` (or passing empty string) returns all owners
- Page size is fixed at 5

### HTTP Status Codes

| Situation | Status |
|-----------|--------|
| Successful GET/PUT | `200 OK` |
| Successful POST | `201 Created` |
| Validation failure | `400 Bad Request` |
| Resource not found | `404 Not Found` |

### Error Response Shape

All `400` and `404` responses return:
```json
{
  "status": 400,
  "errors": ["field: message", "..."]
}
```
Both apps must return this same structure so contract tests can assert on it.

---

## 3. Contract Test Project (`spring-petclinic-tests`)

### Tech Stack

- Java 17, Maven
- REST-assured + JUnit 5
- No Spring, no Quarkus — plain Java test project

### Configuration

`BASE_URL` environment variable selects the target app (default: `http://localhost:8080`).

```bash
# Run against Spring app
BASE_URL=http://localhost:8080 mvn test

# Run against Quarkus app
BASE_URL=http://localhost:8081 mvn test
```

### Test Structure

```
src/test/java/petclinic/api/
  OwnerApiTest.java     — search, get, create, update owner
  PetApiTest.java       — add pet, update pet
  VisitApiTest.java     — add visit
  VetApiTest.java       — list vets with specialties
  PetTypeApiTest.java   — list pet types
```

### Test Approach

- Each test class sets up its own data via the API (no shared fixtures)
- Write tests use uniquely-named records to avoid ordering collisions
- Tests validate HTTP status codes and response body shapes
- No teardown required — tests are safe to re-run against a populated DB

---

## 4. Spring App Additions (`spring-petclinic`)

Only new REST controllers are added. **No existing code is modified.**

### New Classes

```
org.springframework.samples.petclinic.owner/
  OwnerRestController.java    — GET /api/owners, GET /api/owners/{id},
                                POST /api/owners, PUT /api/owners/{id}
  PetRestController.java      — POST /api/owners/{ownerId}/pets,
                                PUT /api/owners/{ownerId}/pets/{petId}
  VisitRestController.java    — POST /api/owners/{ownerId}/pets/{petId}/visits
  PetTypeRestController.java  — GET /api/pettypes

org.springframework.samples.petclinic.vet/
  VetRestController.java      — GET /api/vets
```

Each controller is annotated `@RestController @RequestMapping("/api/...")` and reuses existing repositories directly. No new services or abstractions are introduced.

---

## 5. Quarkus Project (`spring-petclinic-quarkus`)

### Tech Stack

| Concern | Technology |
|---------|-----------|
| Framework | Quarkus 3.x |
| Language | Java 17 |
| Build | Maven |
| REST | RESTEasy Reactive (JAX-RS) |
| ORM | Hibernate ORM with Panache (Repository pattern) |
| Templating | Qute |
| Validation | Hibernate Validator (`@Valid`) |
| Caching | `quarkus-cache` (`@CacheResult` on vet listing) |
| Databases | H2, MySQL, PostgreSQL (all three via profiles) |

### Package Structure

```
org.quarkus.petclinic
  model/        — BaseEntity, NamedEntity, Person (plain JPA entities)
  owner/        — Owner, Pet, PetType, Visit entities
                  OwnerRepository, PetTypeRepository (PanacheRepository)
                  OwnerResource (Qute HTML), OwnerApiResource (JSON)
                  PetResource, PetApiResource
                  VisitResource, VisitApiResource
  vet/          — Vet, Specialty entities
                  VetRepository (PanacheRepository)
                  VetResource, VetApiResource
  system/       — WelcomeResource, CacheConfiguration
```

### Database Profiles

| Profile | Database | Port |
|---------|----------|------|
| `%dev` (default) | H2 in-memory | — |
| `%mysql` | MySQL 9.x | 3306 |
| `%postgres` | PostgreSQL 18.x | 5432 |

SQL init scripts reused from the original under `src/main/resources/db/{h2,mysql,postgres}/`.

Credentials for all three: username `petclinic`, password `petclinic`, database `petclinic`.

### Key Differences from Spring Version

| Concern | Spring | Quarkus |
|---------|--------|---------|
| Repositories | Spring Data (`JpaRepository`) | Panache (`PanacheRepository`) |
| Caching | `@Cacheable` (JCache/Caffeine) | `@CacheResult` (quarkus-cache) |
| Templates | Thymeleaf | Qute |
| REST | `@RestController` | `@Path` / JAX-RS |
| Lazy loading guard | `open-in-view=false` | Not needed (no open-session-in-view) |

### Qute Templates

Structurally mirror the Thymeleaf originals under `src/main/resources/templates/`. Fragment-based layout is preserved using Qute's `{#include}` and `{#insert}` directives.

---

## 6. Out of Scope

- i18n (`?lang=es`) is preserved in the Quarkus app using Quarkus i18n support but is not covered by contract tests
- Native image compilation (`./mvnw package -Pnative`) is not a migration requirement
- The Quarkus app does not need to match Spring's exact HTML output — only the JSON API contract is verified
