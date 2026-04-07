# Contract Test Project Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create a standalone Maven project (`spring-petclinic-tests`) containing REST-assured contract tests for the PetClinic JSON API that can be pointed at either the Spring or Quarkus app.

**Architecture:** Plain Java 17 Maven project with no framework dependency. A `BaseTest` class reads `BASE_URL` from an environment variable. Each test class covers one API resource. Tests create their own data via the API using unique identifiers to avoid collisions.

**Tech Stack:** Java 17, Maven, REST-assured 5.x, JUnit Jupiter 5.x, Jackson Databind

**Pre-requisite:** The Spring PetClinic app (Plan 1) must be running before executing these tests.

---

## File Map

```
spring-petclinic-tests/          (new repository — create outside existing repo)
  pom.xml
  src/test/java/petclinic/api/
    BaseTest.java                 reads BASE_URL, configures REST-assured
    PetTypeApiTest.java           GET /api/pettypes
    VetApiTest.java               GET /api/vets
    OwnerApiTest.java             GET /api/owners (list/search), GET /api/owners/{id},
                                  POST /api/owners, PUT /api/owners/{id}
    PetApiTest.java               POST /api/owners/{id}/pets, PUT .../pets/{petId}
    VisitApiTest.java             POST .../pets/{petId}/visits
```

---

## Task 1: Bootstrap Maven project

**Files:**
- Create: `pom.xml`

- [ ] **Step 1: Create project directory and pom.xml**

```bash
mkdir -p spring-petclinic-tests/src/test/java/petclinic/api
cd spring-petclinic-tests
git init
```

`pom.xml`:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="https://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>petclinic</groupId>
    <artifactId>spring-petclinic-tests</artifactId>
    <version>1.0-SNAPSHOT</version>
    <packaging>jar</packaging>

    <properties>
        <java.version>17</java.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <rest-assured.version>5.5.0</rest-assured.version>
        <junit.version>5.11.4</junit.version>
        <jackson.version>2.18.2</jackson.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <version>${rest-assured.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>json-path</artifactId>
            <version>${rest-assured.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>${jackson.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>com.fasterxml.jackson.datatype</groupId>
            <artifactId>jackson-datatype-jsr310</artifactId>
            <version>${jackson.version}</version>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.2</version>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **Step 2: Verify Maven resolves dependencies**

```bash
mvn dependency:resolve -q
```
Expected: `BUILD SUCCESS`.

- [ ] **Step 3: Commit**

```bash
git add pom.xml
git commit -m "chore: bootstrap contract test project"
```

---

## Task 2: Add BaseTest configuration

**Files:**
- Create: `src/test/java/petclinic/api/BaseTest.java`

- [ ] **Step 1: Create BaseTest**

`src/test/java/petclinic/api/BaseTest.java`:
```java
package petclinic.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public abstract class BaseTest {

    @BeforeAll
    static void configureRestAssured() {
        String baseUrl = System.getenv().getOrDefault("BASE_URL", "http://localhost:8080");
        RestAssured.baseURI = baseUrl;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected static RequestSpecification jsonRequest() {
        return given().contentType(ContentType.JSON).accept(ContentType.JSON);
    }

}
```

- [ ] **Step 2: Commit**

```bash
git add src/test/java/petclinic/api/BaseTest.java
git commit -m "test: add BaseTest with BASE_URL configuration"
```

---

## Task 3: PetType and Vet tests

**Files:**
- Create: `src/test/java/petclinic/api/PetTypeApiTest.java`
- Create: `src/test/java/petclinic/api/VetApiTest.java`

- [ ] **Step 1: Write PetTypeApiTest**

`src/test/java/petclinic/api/PetTypeApiTest.java`:
```java
package petclinic.api;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

class PetTypeApiTest extends BaseTest {

    @Test
    void listPetTypes_returnsNonEmptyList() {
        given().accept("application/json")
            .when().get("/api/pettypes")
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThan(0)))
            .body("[0].id", notNullValue())
            .body("[0].name", notNullValue());
    }

}
```

- [ ] **Step 2: Write VetApiTest**

`src/test/java/petclinic/api/VetApiTest.java`:
```java
package petclinic.api;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

class VetApiTest extends BaseTest {

    @Test
    void listVets_returnsVetsWithSpecialties() {
        given().accept("application/json")
            .when().get("/api/vets")
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThanOrEqualTo(1)))
            .body("[0].id", notNullValue())
            .body("[0].firstName", notNullValue())
            .body("[0].lastName", notNullValue())
            .body("[0].specialties", notNullValue());
    }

}
```

- [ ] **Step 3: Start the Spring app and run these tests**

In one terminal, start the Spring app:
```bash
cd spring-petclinic && ./mvnw spring-boot:run -q
```

In another terminal, run the tests:
```bash
cd spring-petclinic-tests && BASE_URL=http://localhost:8080 mvn test -Dtest="PetTypeApiTest,VetApiTest" -q
```
Expected: `BUILD SUCCESS`, 2 tests passed.

- [ ] **Step 4: Commit**

```bash
git add src/test/java/petclinic/api/PetTypeApiTest.java \
        src/test/java/petclinic/api/VetApiTest.java
git commit -m "test: add PetType and Vet contract tests"
```

---

## Task 4: Owner API tests

**Files:**
- Create: `src/test/java/petclinic/api/OwnerApiTest.java`

- [ ] **Step 1: Write OwnerApiTest**

`src/test/java/petclinic/api/OwnerApiTest.java`:
```java
package petclinic.api;

import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

class OwnerApiTest extends BaseTest {

    /** Creates an owner with a unique last name to avoid collisions across test runs. */
    private Map<String, String> uniqueOwnerBody() {
        String unique = "Test" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return Map.of(
            "firstName", "Contract",
            "lastName", unique,
            "address", "1 Test St",
            "city", "Testville",
            "telephone", "5555555555"
        );
    }

    private int createOwner(Map<String, String> body) {
        return jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");
    }

    @Test
    void listOwners_defaultPage_returnsPagedResponse() {
        given().accept("application/json")
            .when().get("/api/owners")
            .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("currentPage", equalTo(1))
            .body("totalPages", notNullValue())
            .body("totalItems", notNullValue());
    }

    @Test
    void listOwners_withLastName_filtersResults() {
        Map<String, String> body = uniqueOwnerBody();
        createOwner(body);
        String lastName = body.get("lastName");

        given().accept("application/json")
            .queryParam("lastName", lastName)
            .when().get("/api/owners")
            .then()
            .statusCode(200)
            .body("content", hasSize(greaterThanOrEqualTo(1)))
            .body("content[0].lastName", equalTo(lastName));
    }

    @Test
    void createOwner_validRequest_returns201WithBody() {
        Map<String, String> body = uniqueOwnerBody();

        jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(201)
            .header("Location", not(emptyOrNullString()))
            .body("id", notNullValue())
            .body("firstName", equalTo("Contract"))
            .body("telephone", equalTo("5555555555"))
            .body("pets", notNullValue());
    }

    @Test
    void createOwner_blankFirstName_returns400WithErrors() {
        Map<String, String> body = Map.of(
            "firstName", "",
            "lastName", "Davis",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "5555555555"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(400)
            .body("status", equalTo(400))
            .body("errors", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    void createOwner_invalidTelephone_returns400() {
        Map<String, String> body = Map.of(
            "firstName", "Test",
            "lastName", "User",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "not-a-phone"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(400)
            .body("status", equalTo(400));
    }

    @Test
    void getOwner_found_returnsDetail() {
        Map<String, String> body = uniqueOwnerBody();
        int id = createOwner(body);

        given().accept("application/json")
            .when().get("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
            .body("lastName", equalTo(body.get("lastName")))
            .body("pets", notNullValue());
    }

    @Test
    void getOwner_notFound_returns404() {
        given().accept("application/json")
            .when().get("/api/owners/999999")
            .then()
            .statusCode(404)
            .body("status", equalTo(404));
    }

    @Test
    void updateOwner_validRequest_returns200() {
        Map<String, String> createBody = uniqueOwnerBody();
        int id = createOwner(createBody);

        Map<String, String> updateBody = Map.of(
            "firstName", "Updated",
            "lastName", createBody.get("lastName"),
            "address", "2 New St",
            "city", "Newtown",
            "telephone", "6666666666"
        );

        jsonRequest()
            .body(updateBody)
            .when().put("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
            .body("firstName", equalTo("Updated"))
            .body("city", equalTo("Newtown"));
    }

    @Test
    void updateOwner_notFound_returns404() {
        Map<String, String> body = Map.of(
            "firstName", "Test",
            "lastName", "User",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "5555555555"
        );

        jsonRequest()
            .body(body)
            .when().put("/api/owners/999999")
            .then()
            .statusCode(404);
    }

}
```

- [ ] **Step 2: Run tests against the running Spring app**

```bash
BASE_URL=http://localhost:8080 mvn test -Dtest=OwnerApiTest -q
```
Expected: `BUILD SUCCESS`, 8 tests passed.

- [ ] **Step 3: Commit**

```bash
git add src/test/java/petclinic/api/OwnerApiTest.java
git commit -m "test: add Owner contract tests"
```

---

## Task 5: Pet and Visit API tests

**Files:**
- Create: `src/test/java/petclinic/api/PetApiTest.java`
- Create: `src/test/java/petclinic/api/VisitApiTest.java`

- [ ] **Step 1: Write PetApiTest**

`src/test/java/petclinic/api/PetApiTest.java`:
```java
package petclinic.api;

import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class PetApiTest extends BaseTest {

    private int ownerId;
    private int petTypeId;

    @BeforeEach
    void setUp() {
        // Create a fresh owner for each test
        String unique = "Pet" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Pet",
            "lastName", unique,
            "address", "1 Pet St",
            "city", "Petville",
            "telephone", "5555555555"
        );
        ownerId = jsonRequest()
            .body(ownerBody)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");

        // Get a pet type id from the API
        petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200)
            .extract().path("[0].id");
    }

    @Test
    void addPet_validRequest_returns201() {
        Map<String, Object> body = Map.of(
            "name", "Leo",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("Leo"))
            .body("birthDate", equalTo("2010-09-07"))
            .body("type.id", equalTo(petTypeId));
    }

    @Test
    void addPet_ownerNotFound_returns404() {
        Map<String, Object> body = Map.of(
            "name", "Leo",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/999999/pets")
            .then()
            .statusCode(404);
    }

    @Test
    void updatePet_validRequest_returns200() {
        // First add a pet
        Map<String, Object> addBody = Map.of(
            "name", "OriginalName",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );
        int petId = jsonRequest()
            .body(addBody)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201)
            .extract().path("id");

        // Then update it
        Map<String, Object> updateBody = Map.of(
            "name", "UpdatedName",
            "birthDate", "2011-01-15",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(updateBody)
            .when().put("/api/owners/" + ownerId + "/pets/" + petId)
            .then()
            .statusCode(200)
            .body("id", equalTo(petId))
            .body("name", equalTo("UpdatedName"))
            .body("birthDate", equalTo("2011-01-15"));
    }

    @Test
    void updatePet_petNotFound_returns404() {
        Map<String, Object> body = Map.of(
            "name", "Leo",
            "birthDate", "2010-09-07",
            "typeId", petTypeId
        );

        jsonRequest()
            .body(body)
            .when().put("/api/owners/" + ownerId + "/pets/999999")
            .then()
            .statusCode(404);
    }

}
```

- [ ] **Step 2: Write VisitApiTest**

`src/test/java/petclinic/api/VisitApiTest.java`:
```java
package petclinic.api;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

class VisitApiTest extends BaseTest {

    private int ownerId;
    private int petId;

    @BeforeEach
    void setUp() {
        // Create owner
        String unique = "Visit" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Visit",
            "lastName", unique,
            "address", "1 Visit St",
            "city", "Visitville",
            "telephone", "5555555555"
        );
        ownerId = jsonRequest()
            .body(ownerBody)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");

        // Get a pet type
        int petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200)
            .extract().path("[0].id");

        // Create a pet
        Map<String, Object> petBody = Map.of(
            "name", "VisitPet",
            "birthDate", "2015-01-01",
            "typeId", petTypeId
        );
        petId = jsonRequest()
            .body(petBody)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201)
            .extract().path("id");
    }

    @Test
    void addVisit_validRequest_returns201() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "annual checkup"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("date", equalTo("2024-03-15"))
            .body("description", equalTo("annual checkup"));
    }

    @Test
    void addVisit_ownerNotFound_returns404() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "annual checkup"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/999999/pets/" + petId + "/visits")
            .then()
            .statusCode(404);
    }

    @Test
    void addVisit_petNotFound_returns404() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "annual checkup"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/999999/visits")
            .then()
            .statusCode(404);
    }

    @Test
    void addVisit_blankDescription_returns400() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", ""
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then()
            .statusCode(400)
            .body("status", equalTo(400));
    }

    @Test
    void visitAppearsInOwnerDetail_afterAdding() {
        Map<String, String> body = Map.of(
            "date", "2024-03-15",
            "description", "checkup after adding"
        );

        jsonRequest()
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then().statusCode(201);

        given().accept("application/json")
            .when().get("/api/owners/" + ownerId)
            .then()
            .statusCode(200)
            .body("pets[0].visits[0].description", equalTo("checkup after adding"));
    }

}
```

- [ ] **Step 3: Run all tests against the running Spring app**

```bash
BASE_URL=http://localhost:8080 mvn test -q
```
Expected: `BUILD SUCCESS`, all tests pass.

- [ ] **Step 4: Commit**

```bash
git add src/test/java/petclinic/api/PetApiTest.java \
        src/test/java/petclinic/api/VisitApiTest.java
git commit -m "test: add Pet and Visit contract tests"
```

- [ ] **Step 5: Tag the baseline**

```bash
git tag v1.0-spring-baseline
```
