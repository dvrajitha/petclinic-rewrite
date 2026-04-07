# PetClinic Rewrite

Monorepo comparing Spring Boot and Quarkus implementations of the PetClinic REST API.

## Projects

| Directory | Description |
|-----------|-------------|
| `spring-petclinic/` | Original Spring Boot app with added REST API endpoints |
| `spring-petclinic-quarkus/` | Quarkus rewrite of the same REST API |
| `spring-petclinic-tests/` | Standalone contract tests (REST-assured) runnable against either app |

## Running

```bash
# Spring Boot (port 8080)
cd spring-petclinic && ./mvnw spring-boot:run

# Quarkus (port 8081)
cd spring-petclinic-quarkus && ./mvnw quarkus:dev -Dquarkus.http.port=8081

# Contract tests (point at either app)
cd spring-petclinic-tests
BASE_URL=http://localhost:8080 mvn test   # against Spring
BASE_URL=http://localhost:8081 mvn test   # against Quarkus
```
