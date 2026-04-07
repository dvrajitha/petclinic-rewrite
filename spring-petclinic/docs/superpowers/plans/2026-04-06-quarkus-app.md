# Quarkus PetClinic Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a new `spring-petclinic-quarkus` repository that implements the full PetClinic JSON REST API using Quarkus, Hibernate ORM with Panache (Repository pattern), and Qute templates.

**Architecture:** JAX-RS resources in `org.quarkus.petclinic` package mirror the domain structure of the original. `PanacheRepository` classes replace Spring Data repositories. API resources expose `/api/...` endpoints identical to those defined in the contract. HTML resources serve Qute templates. Shared DTO records and a JAX-RS `ExceptionMapper` handle the error contract.

**Tech Stack:** Quarkus 3.x, Java 17, Maven, RESTEasy Reactive, Hibernate ORM with Panache, Qute, Hibernate Validator, quarkus-cache (Caffeine), H2/MySQL/PostgreSQL JDBC drivers

---

## File Map

```
spring-petclinic-quarkus/
  pom.xml
  src/main/resources/
    application.properties               H2 dev config + mysql/postgres profiles
    db/h2/schema.sql + data.sql          (copied from original)
    db/mysql/schema.sql + data.sql       (copied from original)
    db/postgres/schema.sql + data.sql    (copied from original)
    templates/
      layout.html                        Qute base layout
      index.html                         Welcome page
      owners/
        ownersList.html
        ownerDetails.html
        createOrUpdateOwnerForm.html
        findOwners.html
      pets/
        createOrUpdatePetForm.html
        createOrUpdateVisitForm.html
      vets/
        vetList.html

  src/main/java/org/quarkus/petclinic/
    model/
      BaseEntity.java
      NamedEntity.java
      Person.java
    owner/
      Owner.java
      Pet.java
      PetType.java
      Visit.java
      OwnerRepository.java
      PetTypeRepository.java
      OwnerResource.java               HTML (Qute)
      PetResource.java                 HTML (Qute)
      VisitResource.java               HTML (Qute)
      OwnerApiResource.java            JSON /api/owners
      PetApiResource.java              JSON /api/owners/{id}/pets
      VisitApiResource.java            JSON /api/owners/{id}/pets/{id}/visits
      PetTypeApiResource.java          JSON /api/pettypes
    vet/
      Specialty.java
      Vet.java
      VetRepository.java
      VetResource.java                 HTML (Qute)
      VetApiResource.java              JSON /api/vets
    system/
      WelcomeResource.java
    api/
      ErrorResponse.java
      PagedResponse.java
      OwnerSummary.java
      OwnerDetail.java
      PetDetail.java
      PetTypeDetail.java
      VisitDetail.java
      VetDetail.java
      SpecialtyDetail.java
      OwnerRequest.java
      PetRequest.java
      VisitRequest.java
      ResourceNotFoundException.java
      NotFoundExceptionMapper.java
      ValidationExceptionMapper.java

  src/test/java/org/quarkus/petclinic/
    owner/OwnerApiResourceTest.java
    owner/PetApiResourceTest.java
    owner/VisitApiResourceTest.java
    owner/PetTypeApiResourceTest.java
    vet/VetApiResourceTest.java
```

---

## Task 1: Bootstrap Quarkus project

**Files:**
- Create: `pom.xml`

- [ ] **Step 1: Generate the project with Quarkus CLI (or Maven)**

Run this from your projects directory (outside `spring-petclinic`):
```bash
mvn io.quarkus.platform:quarkus-maven-plugin:3.18.4:create \
    -DprojectGroupId=org.quarkus.petclinic \
    -DprojectArtifactId=spring-petclinic-quarkus \
    -DprojectVersion=1.0-SNAPSHOT \
    -Dextensions="resteasy-reactive-jackson,hibernate-orm-panache,jdbc-h2,jdbc-mysql,jdbc-postgresql,qute,resteasy-reactive-qute,hibernate-validator,cache,smallrye-health" \
    -DnoCode
cd spring-petclinic-quarkus
git init && git add . && git commit -m "chore: bootstrap Quarkus project"
```

- [ ] **Step 2: Verify the project builds**

```bash
./mvnw verify -q
```
Expected: `BUILD SUCCESS`.

---

## Task 2: Configure database profiles and SQL scripts

**Files:**
- Modify: `src/main/resources/application.properties`
- Create: `src/main/resources/db/h2/schema.sql`
- Create: `src/main/resources/db/h2/data.sql`
- Create: `src/main/resources/db/mysql/schema.sql`
- Create: `src/main/resources/db/mysql/data.sql`
- Create: `src/main/resources/db/postgres/schema.sql`
- Create: `src/main/resources/db/postgres/data.sql`

- [ ] **Step 1: Copy SQL scripts from the original repo**

```bash
cp -r ../spring-petclinic/src/main/resources/db ./src/main/resources/
```

- [ ] **Step 2: Configure application.properties**

Replace the contents of `src/main/resources/application.properties` with:
```properties
# Default (H2 - dev mode)
quarkus.datasource.db-kind=h2
quarkus.datasource.jdbc.url=jdbc:h2:mem:petclinic;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
quarkus.hibernate-orm.database.generation=none
quarkus.hibernate-orm.sql-load-script=db/h2/schema.sql,db/h2/data.sql
quarkus.hibernate-orm.physical-naming-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategySnakeCaseImpl
quarkus.hibernate-orm.fetch.batch-size=16

# MySQL profile
%mysql.quarkus.datasource.db-kind=mysql
%mysql.quarkus.datasource.username=petclinic
%mysql.quarkus.datasource.password=petclinic
%mysql.quarkus.datasource.jdbc.url=jdbc:mysql://localhost:3306/petclinic
%mysql.quarkus.hibernate-orm.sql-load-script=db/mysql/schema.sql,db/mysql/data.sql

# PostgreSQL profile
%postgres.quarkus.datasource.db-kind=postgresql
%postgres.quarkus.datasource.username=petclinic
%postgres.quarkus.datasource.password=petclinic
%postgres.quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/petclinic
%postgres.quarkus.hibernate-orm.sql-load-script=db/postgres/schema.sql,db/postgres/data.sql

# Jackson
quarkus.jackson.write-dates-as-timestamps=false

# HTTP
quarkus.http.port=8081
```

- [ ] **Step 3: Commit**

```bash
git add src/main/resources/
git commit -m "chore: configure database profiles and SQL init scripts"
```

---

## Task 3: Add model package entities

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/model/BaseEntity.java`
- Create: `src/main/java/org/quarkus/petclinic/model/NamedEntity.java`
- Create: `src/main/java/org/quarkus/petclinic/model/Person.java`

- [ ] **Step 1: Create BaseEntity**

`src/main/java/org/quarkus/petclinic/model/BaseEntity.java`:
```java
package org.quarkus.petclinic.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.io.Serializable;

@MappedSuperclass
public class BaseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public boolean isNew() {
        return this.id == null;
    }

}
```

- [ ] **Step 2: Create NamedEntity**

`src/main/java/org/quarkus/petclinic/model/NamedEntity.java`:
```java
package org.quarkus.petclinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;

@MappedSuperclass
public class NamedEntity extends BaseEntity {

    @Column
    @NotBlank
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return name != null ? name : "<null>";
    }

}
```

- [ ] **Step 3: Create Person**

`src/main/java/org/quarkus/petclinic/model/Person.java`:
```java
package org.quarkus.petclinic.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotBlank;

@MappedSuperclass
public class Person extends BaseEntity {

    @Column
    @NotBlank
    private String firstName;

    @Column
    @NotBlank
    private String lastName;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

}
```

- [ ] **Step 4: Build to verify**

```bash
./mvnw compile -q
```
Expected: `BUILD SUCCESS`.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/model/
git commit -m "feat: add model base entities"
```

---

## Task 4: Add owner package entities and repositories

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/owner/PetType.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/Visit.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/Pet.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/Owner.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/OwnerRepository.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/PetTypeRepository.java`

- [ ] **Step 1: Create PetType**

`src/main/java/org/quarkus/petclinic/owner/PetType.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.NamedEntity;

@Entity
@Table(name = "types")
public class PetType extends NamedEntity {
}
```

- [ ] **Step 2: Create Visit**

`src/main/java/org/quarkus/petclinic/owner/Visit.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import org.quarkus.petclinic.model.BaseEntity;

import java.time.LocalDate;

@Entity
@Table(name = "visits")
public class Visit extends BaseEntity {

    @Column(name = "visit_date")
    private LocalDate date;

    @NotBlank
    private String description;

    public Visit() {
        this.date = LocalDate.now();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
```

- [ ] **Step 3: Create Pet**

`src/main/java/org/quarkus/petclinic/owner/Pet.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.NamedEntity;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "pets")
public class Pet extends NamedEntity {

    @Column
    private LocalDate birthDate;

    @ManyToOne
    @JoinColumn(name = "type_id")
    private PetType type;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "pet_id")
    @OrderBy("date ASC")
    private final Set<Visit> visits = new LinkedHashSet<>();

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public PetType getType() {
        return type;
    }

    public void setType(PetType type) {
        this.type = type;
    }

    public Collection<Visit> getVisits() {
        return visits;
    }

    public void addVisit(Visit visit) {
        visits.add(visit);
    }

}
```

- [ ] **Step 4: Create Owner**

`src/main/java/org/quarkus/petclinic/owner/Owner.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.quarkus.petclinic.model.Person;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "owners")
public class Owner extends Person {

    @Column
    @NotBlank
    private String address;

    @Column
    @NotBlank
    private String city;

    @Column
    @NotBlank
    @Pattern(regexp = "\\d{10}", message = "must be a 10-digit number")
    private String telephone;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id")
    @OrderBy("name")
    private final List<Pet> pets = new ArrayList<>();

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public List<Pet> getPets() { return pets; }

    public void addPet(Pet pet) {
        if (pet.isNew()) {
            pets.add(pet);
        }
    }

    public Pet getPet(Integer id) {
        return pets.stream()
            .filter(p -> !p.isNew() && Objects.equals(p.getId(), id))
            .findFirst().orElse(null);
    }

    public Pet getPet(String name) {
        return pets.stream()
            .filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(name))
            .findFirst().orElse(null);
    }

    public void addVisit(Integer petId, Visit visit) {
        Pet pet = getPet(petId);
        if (pet == null) throw new IllegalArgumentException("Invalid Pet id: " + petId);
        pet.addVisit(visit);
    }

}
```

- [ ] **Step 5: Create OwnerRepository**

`src/main/java/org/quarkus/petclinic/owner/OwnerRepository.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class OwnerRepository implements PanacheRepository<Owner> {

    public List<Owner> findByLastNameStartingWith(String lastName, int page, int pageSize) {
        return find("lastName like ?1", lastName + "%")
            .page(page, pageSize)
            .list();
    }

    public long countByLastNameStartingWith(String lastName) {
        return count("lastName like ?1", lastName + "%");
    }

}
```

- [ ] **Step 6: Create PetTypeRepository**

`src/main/java/org/quarkus/petclinic/owner/PetTypeRepository.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class PetTypeRepository implements PanacheRepository<PetType> {

    public List<PetType> findAllOrderedByName() {
        return listAll(Sort.ascending("name"));
    }

}
```

- [ ] **Step 7: Build to verify**

```bash
./mvnw compile -q
```
Expected: `BUILD SUCCESS`.

- [ ] **Step 8: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/owner/
git commit -m "feat: add owner package entities and repositories"
```

---

## Task 5: Add vet package entities and repository

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/vet/Specialty.java`
- Create: `src/main/java/org/quarkus/petclinic/vet/Vet.java`
- Create: `src/main/java/org/quarkus/petclinic/vet/VetRepository.java`

- [ ] **Step 1: Create Specialty**

`src/main/java/org/quarkus/petclinic/vet/Specialty.java`:
```java
package org.quarkus.petclinic.vet;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.NamedEntity;

@Entity
@Table(name = "specialties")
public class Specialty extends NamedEntity {
}
```

- [ ] **Step 2: Create Vet**

`src/main/java/org/quarkus/petclinic/vet/Vet.java`:
```java
package org.quarkus.petclinic.vet;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.Person;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "vets")
public class Vet extends Person {

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "vet_specialties",
        joinColumns = @JoinColumn(name = "vet_id"),
        inverseJoinColumns = @JoinColumn(name = "specialty_id"))
    private Set<Specialty> specialties = new HashSet<>();

    public List<Specialty> getSpecialties() {
        return specialties.stream()
            .sorted(Comparator.comparing(Specialty::getName))
            .collect(Collectors.toList());
    }

    public void addSpecialty(Specialty specialty) {
        specialties.add(specialty);
    }

    public int getNrOfSpecialties() {
        return specialties.size();
    }

}
```

- [ ] **Step 3: Create VetRepository**

`src/main/java/org/quarkus/petclinic/vet/VetRepository.java`:
```java
package org.quarkus.petclinic.vet;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VetRepository implements PanacheRepository<Vet> {

    @CacheResult(cacheName = "vets")
    public List<Vet> findAllVets() {
        return listAll();
    }

}
```

- [ ] **Step 4: Build to verify**

```bash
./mvnw compile -q
```
Expected: `BUILD SUCCESS`.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/vet/
git commit -m "feat: add vet package entities and repository"
```

---

## Task 6: Add API DTOs and exception mappers

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/api/` (all DTO records + mappers)

- [ ] **Step 1: Create response and request DTOs**

`src/main/java/org/quarkus/petclinic/api/ErrorResponse.java`:
```java
package org.quarkus.petclinic.api;
import java.util.List;
public record ErrorResponse(int status, List<String> errors) {}
```

`src/main/java/org/quarkus/petclinic/api/PagedResponse.java`:
```java
package org.quarkus.petclinic.api;
import java.util.List;
public record PagedResponse<T>(List<T> content, int currentPage, int totalPages, long totalItems) {}
```

`src/main/java/org/quarkus/petclinic/api/OwnerSummary.java`:
```java
package org.quarkus.petclinic.api;
public record OwnerSummary(Integer id, String firstName, String lastName,
        String address, String city, String telephone) {}
```

`src/main/java/org/quarkus/petclinic/api/VisitDetail.java`:
```java
package org.quarkus.petclinic.api;
import java.time.LocalDate;
public record VisitDetail(Integer id, LocalDate date, String description) {}
```

`src/main/java/org/quarkus/petclinic/api/PetTypeDetail.java`:
```java
package org.quarkus.petclinic.api;
public record PetTypeDetail(Integer id, String name) {}
```

`src/main/java/org/quarkus/petclinic/api/PetDetail.java`:
```java
package org.quarkus.petclinic.api;
import java.time.LocalDate;
import java.util.List;
public record PetDetail(Integer id, String name, LocalDate birthDate,
        PetTypeDetail type, List<VisitDetail> visits) {}
```

`src/main/java/org/quarkus/petclinic/api/OwnerDetail.java`:
```java
package org.quarkus.petclinic.api;
import java.util.List;
public record OwnerDetail(Integer id, String firstName, String lastName,
        String address, String city, String telephone, List<PetDetail> pets) {}
```

`src/main/java/org/quarkus/petclinic/api/SpecialtyDetail.java`:
```java
package org.quarkus.petclinic.api;
public record SpecialtyDetail(Integer id, String name) {}
```

`src/main/java/org/quarkus/petclinic/api/VetDetail.java`:
```java
package org.quarkus.petclinic.api;
import java.util.List;
public record VetDetail(Integer id, String firstName, String lastName,
        List<SpecialtyDetail> specialties) {}
```

`src/main/java/org/quarkus/petclinic/api/OwnerRequest.java`:
```java
package org.quarkus.petclinic.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record OwnerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String address,
        @NotBlank String city,
        @NotBlank @Pattern(regexp = "\\d{10}", message = "must be a 10-digit number") String telephone) {}
```

`src/main/java/org/quarkus/petclinic/api/PetRequest.java`:
```java
package org.quarkus.petclinic.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
public record PetRequest(@NotBlank String name, LocalDate birthDate, @NotNull Integer typeId) {}
```

`src/main/java/org/quarkus/petclinic/api/VisitRequest.java`:
```java
package org.quarkus.petclinic.api;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
public record VisitRequest(LocalDate date, @NotBlank String description) {}
```

`src/main/java/org/quarkus/petclinic/api/ResourceNotFoundException.java`:
```java
package org.quarkus.petclinic.api;
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) { super(message); }
}
```

- [ ] **Step 2: Create exception mappers**

`src/main/java/org/quarkus/petclinic/api/NotFoundExceptionMapper.java`:
```java
package org.quarkus.petclinic.api;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;

@Provider
public class NotFoundExceptionMapper implements ExceptionMapper<ResourceNotFoundException> {

    @Override
    public Response toResponse(ResourceNotFoundException ex) {
        return Response.status(Response.Status.NOT_FOUND)
            .entity(new ErrorResponse(404, List.of(ex.getMessage())))
            .build();
    }

}
```

`src/main/java/org/quarkus/petclinic/api/ValidationExceptionMapper.java`:
```java
package org.quarkus.petclinic.api;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException ex) {
        List<String> errors = ex.getConstraintViolations().stream()
            .map(v -> {
                String path = v.getPropertyPath().toString();
                String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                return field + ": " + v.getMessage();
            })
            .toList();
        return Response.status(Response.Status.BAD_REQUEST)
            .entity(new ErrorResponse(400, errors))
            .build();
    }

}
```

- [ ] **Step 3: Build to verify**

```bash
./mvnw compile -q
```
Expected: `BUILD SUCCESS`.

- [ ] **Step 4: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/api/
git commit -m "feat: add API DTOs and exception mappers"
```

---

## Task 7: PetType API resource + test

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/owner/PetTypeApiResource.java`
- Create: `src/test/java/org/quarkus/petclinic/owner/PetTypeApiResourceTest.java`

- [ ] **Step 1: Write the failing test**

`src/test/java/org/quarkus/petclinic/owner/PetTypeApiResourceTest.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class PetTypeApiResourceTest {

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

- [ ] **Step 2: Run test to verify it fails**

```bash
./mvnw test -Dtest=PetTypeApiResourceTest -q
```
Expected: FAIL — 404 or class not found.

- [ ] **Step 3: Create PetTypeApiResource**

`src/main/java/org/quarkus/petclinic/owner/PetTypeApiResource.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.quarkus.petclinic.api.PetTypeDetail;

import java.util.List;

@Path("/api/pettypes")
@Produces(MediaType.APPLICATION_JSON)
public class PetTypeApiResource {

    @Inject
    PetTypeRepository petTypeRepository;

    @GET
    public Response listPetTypes() {
        List<PetTypeDetail> types = petTypeRepository.findAllOrderedByName().stream()
            .map(t -> new PetTypeDetail(t.getId(), t.getName()))
            .toList();
        return Response.ok(types).build();
    }

}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
./mvnw test -Dtest=PetTypeApiResourceTest -q
```
Expected: `BUILD SUCCESS`, 1 test passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/owner/PetTypeApiResource.java \
        src/test/java/org/quarkus/petclinic/owner/PetTypeApiResourceTest.java
git commit -m "feat: add GET /api/pettypes endpoint"
```

---

## Task 8: Vet API resource + test

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/vet/VetApiResource.java`
- Create: `src/test/java/org/quarkus/petclinic/vet/VetApiResourceTest.java`

- [ ] **Step 1: Write the failing test**

`src/test/java/org/quarkus/petclinic/vet/VetApiResourceTest.java`:
```java
package org.quarkus.petclinic.vet;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class VetApiResourceTest {

    @Test
    void listVets_returnsVetsWithSpecialties() {
        given().accept("application/json")
            .when().get("/api/vets")
            .then()
            .statusCode(200)
            .body("$", hasSize(greaterThanOrEqualTo(1)))
            .body("[0].id", notNullValue())
            .body("[0].firstName", notNullValue())
            .body("[0].specialties", notNullValue());
    }

}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./mvnw test -Dtest=VetApiResourceTest -q
```
Expected: FAIL — 404.

- [ ] **Step 3: Create VetApiResource**

`src/main/java/org/quarkus/petclinic/vet/VetApiResource.java`:
```java
package org.quarkus.petclinic.vet;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.quarkus.petclinic.api.SpecialtyDetail;
import org.quarkus.petclinic.api.VetDetail;

import java.util.List;

@Path("/api/vets")
@Produces(MediaType.APPLICATION_JSON)
public class VetApiResource {

    @Inject
    VetRepository vetRepository;

    @GET
    public Response listVets() {
        List<VetDetail> vets = vetRepository.findAllVets().stream()
            .map(vet -> {
                List<SpecialtyDetail> specialties = vet.getSpecialties().stream()
                    .map(s -> new SpecialtyDetail(s.getId(), s.getName()))
                    .toList();
                return new VetDetail(vet.getId(), vet.getFirstName(), vet.getLastName(), specialties);
            })
            .toList();
        return Response.ok(vets).build();
    }

}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
./mvnw test -Dtest=VetApiResourceTest -q
```
Expected: `BUILD SUCCESS`, 1 test passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/vet/VetApiResource.java \
        src/test/java/org/quarkus/petclinic/vet/VetApiResourceTest.java
git commit -m "feat: add GET /api/vets endpoint"
```

---

## Task 9: Owner API resource + test

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/owner/OwnerApiResource.java`
- Create: `src/test/java/org/quarkus/petclinic/owner/OwnerApiResourceTest.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/org/quarkus/petclinic/owner/OwnerApiResourceTest.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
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

@QuarkusTest
class OwnerApiResourceTest {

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
        return given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners")
            .then().statusCode(201)
            .extract().path("id");
    }

    @Test
    void listOwners_returnsPagedResponse() {
        given().accept("application/json")
            .when().get("/api/owners")
            .then()
            .statusCode(200)
            .body("content", notNullValue())
            .body("currentPage", equalTo(1))
            .body("totalItems", notNullValue());
    }

    @Test
    void createOwner_validRequest_returns201() {
        Map<String, String> body = uniqueOwnerBody();

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(201)
            .header("Location", not(emptyOrNullString()))
            .body("id", notNullValue())
            .body("firstName", equalTo("Contract"))
            .body("pets", notNullValue());
    }

    @Test
    void createOwner_blankFirstName_returns400() {
        Map<String, String> body = Map.of(
            "firstName", "",
            "lastName", "Davis",
            "address", "1 Main St",
            "city", "Springfield",
            "telephone", "5555555555"
        );

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners")
            .then()
            .statusCode(400)
            .body("status", equalTo(400))
            .body("errors", hasSize(greaterThanOrEqualTo(1)));
    }

    @Test
    void getOwner_found_returnsDetail() {
        int id = createOwner(uniqueOwnerBody());

        given().accept("application/json")
            .when().get("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("id", equalTo(id))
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

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(updateBody)
            .when().put("/api/owners/" + id)
            .then()
            .statusCode(200)
            .body("firstName", equalTo("Updated"))
            .body("city", equalTo("Newtown"));
    }

}
```

- [ ] **Step 2: Run tests to verify they fail**

```bash
./mvnw test -Dtest=OwnerApiResourceTest -q
```
Expected: FAIL — 404.

- [ ] **Step 3: Create OwnerApiResource**

`src/main/java/org/quarkus/petclinic/owner/OwnerApiResource.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.quarkus.petclinic.api.OwnerDetail;
import org.quarkus.petclinic.api.OwnerRequest;
import org.quarkus.petclinic.api.OwnerSummary;
import org.quarkus.petclinic.api.PagedResponse;
import org.quarkus.petclinic.api.PetDetail;
import org.quarkus.petclinic.api.PetTypeDetail;
import org.quarkus.petclinic.api.ResourceNotFoundException;
import org.quarkus.petclinic.api.VisitDetail;

import java.net.URI;
import java.util.List;

@Path("/api/owners")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OwnerApiResource {

    private static final int PAGE_SIZE = 5;

    @Inject
    OwnerRepository ownerRepository;

    @GET
    public Response listOwners(
            @QueryParam("lastName") @DefaultValue("") String lastName,
            @QueryParam("page") @DefaultValue("1") int page) {
        List<Owner> owners = ownerRepository.findByLastNameStartingWith(lastName, page - 1, PAGE_SIZE);
        long total = ownerRepository.countByLastNameStartingWith(lastName);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        List<OwnerSummary> content = owners.stream().map(this::toSummary).toList();
        return Response.ok(new PagedResponse<>(content, page, totalPages, total)).build();
    }

    @GET
    @Path("/{id}")
    public Response getOwner(@PathParam("id") Integer id) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
        return Response.ok(toDetail(owner)).build();
    }

    @POST
    @Transactional
    public Response createOwner(@Valid OwnerRequest request, @Context UriInfo uriInfo) {
        Owner owner = new Owner();
        applyRequest(owner, request);
        ownerRepository.persist(owner);
        URI location = uriInfo.getAbsolutePathBuilder().path(owner.getId().toString()).build();
        return Response.created(location).entity(toDetail(owner)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateOwner(@PathParam("id") Integer id, @Valid OwnerRequest request) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
        applyRequest(owner, request);
        return Response.ok(toDetail(owner)).build();
    }

    private void applyRequest(Owner owner, OwnerRequest request) {
        owner.setFirstName(request.firstName());
        owner.setLastName(request.lastName());
        owner.setAddress(request.address());
        owner.setCity(request.city());
        owner.setTelephone(request.telephone());
    }

    private OwnerSummary toSummary(Owner owner) {
        return new OwnerSummary(owner.getId(), owner.getFirstName(), owner.getLastName(),
            owner.getAddress(), owner.getCity(), owner.getTelephone());
    }

    OwnerDetail toDetail(Owner owner) {
        List<PetDetail> pets = owner.getPets().stream().map(this::toPetDetail).toList();
        return new OwnerDetail(owner.getId(), owner.getFirstName(), owner.getLastName(),
            owner.getAddress(), owner.getCity(), owner.getTelephone(), pets);
    }

    PetDetail toPetDetail(Pet pet) {
        PetTypeDetail typeDetail = pet.getType() != null
            ? new PetTypeDetail(pet.getType().getId(), pet.getType().getName()) : null;
        List<VisitDetail> visits = pet.getVisits().stream()
            .map(v -> new VisitDetail(v.getId(), v.getDate(), v.getDescription()))
            .toList();
        return new PetDetail(pet.getId(), pet.getName(), pet.getBirthDate(), typeDetail, visits);
    }

}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./mvnw test -Dtest=OwnerApiResourceTest -q
```
Expected: `BUILD SUCCESS`, 6 tests passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/owner/OwnerApiResource.java \
        src/test/java/org/quarkus/petclinic/owner/OwnerApiResourceTest.java
git commit -m "feat: add GET/POST/PUT /api/owners endpoints"
```

---

## Task 10: Pet API resource + test

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/owner/PetApiResource.java`
- Create: `src/test/java/org/quarkus/petclinic/owner/PetApiResourceTest.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/org/quarkus/petclinic/owner/PetApiResourceTest.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class PetApiResourceTest {

    private int ownerId;
    private int petTypeId;

    @BeforeEach
    void setUp() {
        String unique = "PetT" + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Test", "lastName", unique,
            "address", "1 St", "city", "City", "telephone", "5555555555"
        );
        ownerId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(ownerBody).when().post("/api/owners")
            .then().statusCode(201).extract().path("id");

        petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200).extract().path("[0].id");
    }

    @Test
    void addPet_validRequest_returns201() {
        Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", petTypeId);

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets")
            .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("name", equalTo("Leo"))
            .body("type.id", equalTo(petTypeId));
    }

    @Test
    void addPet_ownerNotFound_returns404() {
        Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", petTypeId);

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/999999/pets")
            .then().statusCode(404);
    }

    @Test
    void updatePet_validRequest_returns200() {
        Map<String, Object> addBody = Map.of("name", "Original", "birthDate", "2010-01-01", "typeId", petTypeId);
        int petId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(addBody).when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201).extract().path("id");

        Map<String, Object> updateBody = Map.of("name", "Updated", "birthDate", "2011-06-15", "typeId", petTypeId);

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(updateBody)
            .when().put("/api/owners/" + ownerId + "/pets/" + petId)
            .then()
            .statusCode(200)
            .body("name", equalTo("Updated"));
    }

}
```

- [ ] **Step 2: Run tests to verify they fail**

```bash
./mvnw test -Dtest=PetApiResourceTest -q
```
Expected: FAIL — 404.

- [ ] **Step 3: Create PetApiResource**

`src/main/java/org/quarkus/petclinic/owner/PetApiResource.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.quarkus.petclinic.api.PetDetail;
import org.quarkus.petclinic.api.PetRequest;
import org.quarkus.petclinic.api.ResourceNotFoundException;

import java.net.URI;

@Path("/api/owners/{ownerId}/pets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PetApiResource {

    @Inject
    OwnerRepository ownerRepository;

    @Inject
    PetTypeRepository petTypeRepository;

    @Inject
    OwnerApiResource ownerApiResource;

    @POST
    @Transactional
    public Response addPet(@PathParam("ownerId") Integer ownerId,
            @Valid PetRequest request, @Context UriInfo uriInfo) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        PetType type = petTypeRepository.findByIdOptional(request.typeId())
            .orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
        Pet pet = new Pet();
        pet.setName(request.name());
        pet.setBirthDate(request.birthDate());
        pet.setType(type);
        owner.addPet(pet);
        ownerRepository.persist(owner);
        URI location = uriInfo.getAbsolutePathBuilder().path(pet.getId().toString()).build();
        return Response.created(location).entity(ownerApiResource.toPetDetail(pet)).build();
    }

    @PUT
    @Path("/{petId}")
    @Transactional
    public Response updatePet(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId, @Valid PetRequest request) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        Pet pet = owner.getPet(petId);
        if (pet == null) throw new ResourceNotFoundException("Pet not found: " + petId);
        PetType type = petTypeRepository.findByIdOptional(request.typeId())
            .orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
        pet.setName(request.name());
        pet.setBirthDate(request.birthDate());
        pet.setType(type);
        return Response.ok(ownerApiResource.toPetDetail(pet)).build();
    }

}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./mvnw test -Dtest=PetApiResourceTest -q
```
Expected: `BUILD SUCCESS`, 3 tests passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/owner/PetApiResource.java \
        src/test/java/org/quarkus/petclinic/owner/PetApiResourceTest.java
git commit -m "feat: add POST/PUT /api/owners/{id}/pets endpoints"
```

---

## Task 11: Visit API resource + test

**Files:**
- Create: `src/main/java/org/quarkus/petclinic/owner/VisitApiResource.java`
- Create: `src/test/java/org/quarkus/petclinic/owner/VisitApiResourceTest.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/org/quarkus/petclinic/owner/VisitApiResourceTest.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class VisitApiResourceTest {

    private int ownerId;
    private int petId;

    @BeforeEach
    void setUp() {
        String unique = "VstT" + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
        Map<String, String> ownerBody = Map.of(
            "firstName", "Test", "lastName", unique,
            "address", "1 St", "city", "City", "telephone", "5555555555"
        );
        ownerId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(ownerBody).when().post("/api/owners")
            .then().statusCode(201).extract().path("id");

        int petTypeId = given().accept("application/json")
            .when().get("/api/pettypes")
            .then().statusCode(200).extract().path("[0].id");

        Map<String, Object> petBody = Map.of("name", "TestPet", "birthDate", "2015-01-01", "typeId", petTypeId);
        petId = given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(petBody).when().post("/api/owners/" + ownerId + "/pets")
            .then().statusCode(201).extract().path("id");
    }

    @Test
    void addVisit_validRequest_returns201() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "annual checkup");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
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
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "checkup");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/999999/pets/" + petId + "/visits")
            .then().statusCode(404);
    }

    @Test
    void addVisit_petNotFound_returns404() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "checkup");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/999999/visits")
            .then().statusCode(404);
    }

    @Test
    void addVisit_blankDescription_returns400() {
        Map<String, String> body = Map.of("date", "2024-03-15", "description", "");

        given().contentType(ContentType.JSON).accept(ContentType.JSON)
            .body(body)
            .when().post("/api/owners/" + ownerId + "/pets/" + petId + "/visits")
            .then()
            .statusCode(400)
            .body("status", equalTo(400));
    }

}
```

- [ ] **Step 2: Run tests to verify they fail**

```bash
./mvnw test -Dtest=VisitApiResourceTest -q
```
Expected: FAIL — 404.

- [ ] **Step 3: Create VisitApiResource**

`src/main/java/org/quarkus/petclinic/owner/VisitApiResource.java`:
```java
package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.quarkus.petclinic.api.ResourceNotFoundException;
import org.quarkus.petclinic.api.VisitDetail;
import org.quarkus.petclinic.api.VisitRequest;

import java.time.LocalDate;

@Path("/api/owners/{ownerId}/pets/{petId}/visits")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VisitApiResource {

    @Inject
    OwnerRepository ownerRepository;

    @POST
    @Transactional
    public Response addVisit(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId, @Valid VisitRequest request) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        Pet pet = owner.getPet(petId);
        if (pet == null) throw new ResourceNotFoundException("Pet not found: " + petId);
        Visit visit = new Visit();
        visit.setDate(request.date() != null ? request.date() : LocalDate.now());
        visit.setDescription(request.description());
        owner.addVisit(petId, visit);
        ownerRepository.persist(owner);
        return Response.status(Response.Status.CREATED)
            .entity(new VisitDetail(visit.getId(), visit.getDate(), visit.getDescription()))
            .build();
    }

}
```

- [ ] **Step 4: Run all tests to verify everything passes**

```bash
./mvnw test -q
```
Expected: `BUILD SUCCESS`, all tests pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/quarkus/petclinic/owner/VisitApiResource.java \
        src/test/java/org/quarkus/petclinic/owner/VisitApiResourceTest.java
git commit -m "feat: add POST /api/owners/{id}/pets/{id}/visits endpoint"
```

---

## Task 12: Add Qute templates and HTML resources

**Files:**
- Create: `src/main/resources/templates/layout.html`
- Create: `src/main/resources/templates/index.html`
- Create: `src/main/resources/templates/owners/ownersList.html`
- Create: `src/main/resources/templates/owners/ownerDetails.html`
- Create: `src/main/resources/templates/owners/findOwners.html`
- Create: `src/main/resources/templates/owners/createOrUpdateOwnerForm.html`
- Create: `src/main/resources/templates/pets/createOrUpdatePetForm.html`
- Create: `src/main/resources/templates/pets/createOrUpdateVisitForm.html`
- Create: `src/main/resources/templates/vets/vetList.html`
- Create: `src/main/java/org/quarkus/petclinic/system/WelcomeResource.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/OwnerResource.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/PetResource.java`
- Create: `src/main/java/org/quarkus/petclinic/owner/VisitResource.java`
- Create: `src/main/java/org/quarkus/petclinic/vet/VetResource.java`

- [ ] **Step 1: Create the base layout template**

`src/main/resources/templates/layout.html`:
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <title>PetClinic :: {#insert title}A Quarkus Demo{/insert}</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"/>
</head>
<body>
<nav class="navbar navbar-expand-lg navbar-dark bg-dark">
    <div class="container">
        <a class="navbar-brand" href="/">PetClinic</a>
        <div class="navbar-nav">
            <a class="nav-link" href="/owners/find">Find Owners</a>
            <a class="nav-link" href="/vets.html">Veterinarians</a>
        </div>
    </div>
</nav>
<div class="container mt-4">
    {#insert body/}
</div>
</body>
</html>
```

- [ ] **Step 2: Create welcome page template and resource**

`src/main/resources/templates/index.html`:
```html
{#include layout.html}
{#title}Welcome{/title}
{#body}
<div class="jumbotron">
    <h1>Welcome to PetClinic (Quarkus)</h1>
    <p><a class="btn btn-primary" href="/owners/find">Find Owners</a></p>
</div>
{/body}
{/include}
```

`src/main/java/org/quarkus/petclinic/system/WelcomeResource.java`:
```java
package org.quarkus.petclinic.system;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/")
public class WelcomeResource {

    @Inject
    Template index;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index() {
        return index.instance();
    }

}
```

- [ ] **Step 3: Create owner HTML templates**

`src/main/resources/templates/owners/findOwners.html`:
```html
{#include layout.html}
{#title}Find Owners{/title}
{#body}
<h2>Find Owners</h2>
<form method="get" action="/owners">
    <div class="mb-3">
        <label>Last Name</label>
        <input type="text" name="lastName" class="form-control"/>
    </div>
    <button type="submit" class="btn btn-primary">Find Owner</button>
</form>
{/body}
{/include}
```

`src/main/resources/templates/owners/ownersList.html`:
```html
{#include layout.html}
{#title}Owners List{/title}
{#body}
<h2>Owners</h2>
<table class="table">
    <thead><tr><th>Name</th><th>Address</th><th>City</th><th>Telephone</th><th>Pets</th></tr></thead>
    <tbody>
    {#for owner in owners}
    <tr>
        <td><a href="/owners/{owner.id}">{owner.firstName} {owner.lastName}</a></td>
        <td>{owner.address}</td>
        <td>{owner.city}</td>
        <td>{owner.telephone}</td>
        <td>{#for pet in owner.pets}{pet.name} {/for}</td>
    </tr>
    {/for}
    </tbody>
</table>
{/body}
{/include}
```

`src/main/resources/templates/owners/ownerDetails.html`:
```html
{#include layout.html}
{#title}Owner Details{/title}
{#body}
<h2>{owner.firstName} {owner.lastName}</h2>
<p>{owner.address}, {owner.city} | {owner.telephone}</p>
<a href="/owners/{owner.id}/edit" class="btn btn-secondary">Edit Owner</a>
<h3 class="mt-4">Pets</h3>
{#for pet in owner.pets}
<div class="card mb-2">
    <div class="card-body">
        <strong>{pet.name}</strong> — {pet.type.name}, born {pet.birthDate}
        <a href="/owners/{owner.id}/pets/{pet.id}/visits/new" class="btn btn-sm btn-primary ms-2">Add Visit</a>
        <ul class="mt-2">
        {#for visit in pet.visits}<li>{visit.date}: {visit.description}</li>{/for}
        </ul>
    </div>
</div>
{/for}
<a href="/owners/{owner.id}/pets/new" class="btn btn-primary mt-2">Add New Pet</a>
{/body}
{/include}
```

`src/main/resources/templates/owners/createOrUpdateOwnerForm.html`:
```html
{#include layout.html}
{#title}Owner Form{/title}
{#body}
<h2>{#if owner.new}New Owner{#else}Update Owner{/if}</h2>
<form method="post">
    <div class="mb-3"><label>First Name</label>
        <input type="text" name="firstName" value="{owner.firstName}" class="form-control"/></div>
    <div class="mb-3"><label>Last Name</label>
        <input type="text" name="lastName" value="{owner.lastName}" class="form-control"/></div>
    <div class="mb-3"><label>Address</label>
        <input type="text" name="address" value="{owner.address}" class="form-control"/></div>
    <div class="mb-3"><label>City</label>
        <input type="text" name="city" value="{owner.city}" class="form-control"/></div>
    <div class="mb-3"><label>Telephone</label>
        <input type="text" name="telephone" value="{owner.telephone}" class="form-control"/></div>
    <button type="submit" class="btn btn-primary">Save</button>
</form>
{/body}
{/include}
```

- [ ] **Step 4: Create pet and visit HTML templates**

`src/main/resources/templates/pets/createOrUpdatePetForm.html`:
```html
{#include layout.html}
{#title}Pet Form{/title}
{#body}
<h2>{#if pet.new}New Pet{#else}Update Pet{/if}</h2>
<form method="post">
    <div class="mb-3"><label>Name</label>
        <input type="text" name="name" value="{pet.name}" class="form-control"/></div>
    <div class="mb-3"><label>Birth Date</label>
        <input type="date" name="birthDate" value="{pet.birthDate}" class="form-control"/></div>
    <div class="mb-3"><label>Type</label>
        <select name="type.id" class="form-select">
        {#for type in types}
        <option value="{type.id}">{type.name}</option>
        {/for}
        </select>
    </div>
    <button type="submit" class="btn btn-primary">Save</button>
</form>
{/body}
{/include}
```

`src/main/resources/templates/pets/createOrUpdateVisitForm.html`:
```html
{#include layout.html}
{#title}New Visit{/title}
{#body}
<h2>New Visit for {pet.name}</h2>
<form method="post">
    <div class="mb-3"><label>Date</label>
        <input type="date" name="date" class="form-control"/></div>
    <div class="mb-3"><label>Description</label>
        <textarea name="description" class="form-control"></textarea></div>
    <button type="submit" class="btn btn-primary">Add Visit</button>
</form>
{/body}
{/include}
```

- [ ] **Step 5: Create vet HTML template**

`src/main/resources/templates/vets/vetList.html`:
```html
{#include layout.html}
{#title}Veterinarians{/title}
{#body}
<h2>Veterinarians</h2>
<table class="table">
    <thead><tr><th>Name</th><th>Specialties</th></tr></thead>
    <tbody>
    {#for vet in vets}
    <tr>
        <td>{vet.firstName} {vet.lastName}</td>
        <td>{#for s in vet.specialties}{s.name} {/for}</td>
    </tr>
    {/for}
    </tbody>
</table>
{/body}
{/include}
```

- [ ] **Step 6: Create HTML resources**

`src/main/java/org/quarkus/petclinic/owner/OwnerResource.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/owners")
@Produces(MediaType.TEXT_HTML)
public class OwnerResource {

    private static final int PAGE_SIZE = 5;

    @Inject Template findOwners;
    @Inject Template ownersList;
    @Inject Template ownerDetails;
    @Inject Template createOrUpdateOwnerForm;

    @Inject OwnerRepository ownerRepository;

    @GET
    @Path("/find")
    public TemplateInstance findForm() {
        return findOwners.instance();
    }

    @GET
    public Response search(@QueryParam("lastName") @DefaultValue("") String lastName,
            @QueryParam("page") @DefaultValue("1") int page) {
        List<Owner> results = ownerRepository.findByLastNameStartingWith(lastName, page - 1, PAGE_SIZE);
        if (results.size() == 1) {
            return Response.seeOther(URI.create("/owners/" + results.get(0).getId())).build();
        }
        long total = ownerRepository.countByLastNameStartingWith(lastName);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        return Response.ok(ownersList.data("owners", results)
            .data("currentPage", page)
            .data("totalPages", totalPages)
            .data("totalItems", total)).build();
    }

    @GET
    @Path("/{id}")
    public TemplateInstance show(@PathParam("id") Integer id) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Owner not found: " + id));
        return ownerDetails.data("owner", owner);
    }

    @GET
    @Path("/new")
    public TemplateInstance newForm() {
        return createOrUpdateOwnerForm.data("owner", new Owner());
    }

    @POST
    @Path("/new")
    @Transactional
    public Response create(@FormParam("firstName") String firstName,
            @FormParam("lastName") String lastName,
            @FormParam("address") String address,
            @FormParam("city") String city,
            @FormParam("telephone") String telephone) {
        Owner owner = new Owner();
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setAddress(address);
        owner.setCity(city);
        owner.setTelephone(telephone);
        ownerRepository.persist(owner);
        return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
    }

    @GET
    @Path("/{id}/edit")
    public TemplateInstance editForm(@PathParam("id") Integer id) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Owner not found: " + id));
        return createOrUpdateOwnerForm.data("owner", owner);
    }

    @POST
    @Path("/{id}/edit")
    @Transactional
    public Response update(@PathParam("id") Integer id,
            @FormParam("firstName") String firstName,
            @FormParam("lastName") String lastName,
            @FormParam("address") String address,
            @FormParam("city") String city,
            @FormParam("telephone") String telephone) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Owner not found: " + id));
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setAddress(address);
        owner.setCity(city);
        owner.setTelephone(telephone);
        return Response.seeOther(URI.create("/owners/" + id)).build();
    }

}
```

`src/main/java/org/quarkus/petclinic/owner/PetResource.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.time.LocalDate;

@Path("/owners/{ownerId}/pets")
@Produces(MediaType.TEXT_HTML)
public class PetResource {

    @Inject Template createOrUpdatePetForm;
    @Inject OwnerRepository ownerRepository;
    @Inject PetTypeRepository petTypeRepository;

    @GET
    @Path("/new")
    public TemplateInstance newForm(@PathParam("ownerId") Integer ownerId) {
        return createOrUpdatePetForm
            .data("owner", ownerRepository.findById(ownerId))
            .data("pet", new Pet())
            .data("types", petTypeRepository.findAllOrderedByName());
    }

    @POST
    @Path("/new")
    @Transactional
    public Response create(@PathParam("ownerId") Integer ownerId,
            @FormParam("name") String name,
            @FormParam("birthDate") String birthDate,
            @FormParam("type.id") Integer typeId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        PetType type = petTypeRepository.findById(typeId);
        Pet pet = new Pet();
        pet.setName(name);
        pet.setBirthDate(LocalDate.parse(birthDate));
        pet.setType(type);
        owner.addPet(pet);
        ownerRepository.persist(owner);
        return Response.seeOther(URI.create("/owners/" + ownerId)).build();
    }

    @GET
    @Path("/{petId}/edit")
    public TemplateInstance editForm(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        return createOrUpdatePetForm
            .data("owner", owner)
            .data("pet", owner.getPet(petId))
            .data("types", petTypeRepository.findAllOrderedByName());
    }

    @POST
    @Path("/{petId}/edit")
    @Transactional
    public Response update(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId,
            @FormParam("name") String name,
            @FormParam("birthDate") String birthDate,
            @FormParam("type.id") Integer typeId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        Pet pet = owner.getPet(petId);
        pet.setName(name);
        pet.setBirthDate(LocalDate.parse(birthDate));
        pet.setType(petTypeRepository.findById(typeId));
        return Response.seeOther(URI.create("/owners/" + ownerId)).build();
    }

}
```

`src/main/java/org/quarkus/petclinic/owner/VisitResource.java`:
```java
package org.quarkus.petclinic.owner;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.time.LocalDate;

@Path("/owners/{ownerId}/pets/{petId}/visits")
@Produces(MediaType.TEXT_HTML)
public class VisitResource {

    @Inject Template createOrUpdateVisitForm;
    @Inject OwnerRepository ownerRepository;

    @GET
    @Path("/new")
    public TemplateInstance newForm(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        return createOrUpdateVisitForm
            .data("owner", owner)
            .data("pet", owner.getPet(petId));
    }

    @POST
    @Path("/new")
    @Transactional
    public Response create(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId,
            @FormParam("date") String date,
            @FormParam("description") String description) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        Visit visit = new Visit();
        visit.setDate(date != null && !date.isEmpty() ? LocalDate.parse(date) : LocalDate.now());
        visit.setDescription(description);
        owner.addVisit(petId, visit);
        ownerRepository.persist(owner);
        return Response.seeOther(URI.create("/owners/" + ownerId)).build();
    }

}
```

`src/main/java/org/quarkus/petclinic/vet/VetResource.java`:
```java
package org.quarkus.petclinic.vet;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/vets.html")
@Produces(MediaType.TEXT_HTML)
public class VetResource {

    @Inject Template vetList;
    @Inject VetRepository vetRepository;

    @GET
    public TemplateInstance list(@QueryParam("page") @DefaultValue("1") int page) {
        return vetList.data("vets", vetRepository.findAllVets())
            .data("currentPage", page);
    }

}
```

- [ ] **Step 7: Build and start the app in dev mode to verify HTML pages load**

```bash
./mvnw quarkus:dev
```

Open browser and verify these pages load without errors:
- `http://localhost:8081/` — welcome page
- `http://localhost:8081/owners/find` — find owners
- `http://localhost:8081/vets.html` — vet list

Press `q` to stop dev mode.

- [ ] **Step 8: Run all tests**

```bash
./mvnw test -q
```
Expected: `BUILD SUCCESS`, all tests pass.

- [ ] **Step 9: Commit**

```bash
git add src/main/resources/templates/ \
        src/main/java/org/quarkus/petclinic/system/ \
        src/main/java/org/quarkus/petclinic/owner/OwnerResource.java \
        src/main/java/org/quarkus/petclinic/owner/PetResource.java \
        src/main/java/org/quarkus/petclinic/owner/VisitResource.java \
        src/main/java/org/quarkus/petclinic/vet/VetResource.java
git commit -m "feat: add Qute templates and HTML resources"
```

---

## Task 13: Run contract tests to verify parity

- [ ] **Step 1: Start the Quarkus app**

```bash
./mvnw quarkus:dev -Dquarkus.args="--quarkus.http.port=8081"
```
Or if `application.properties` already sets port 8081:
```bash
./mvnw quarkus:dev
```

- [ ] **Step 2: Run the contract tests against the Quarkus app**

From the `spring-petclinic-tests` directory:
```bash
BASE_URL=http://localhost:8081 mvn test -q
```
Expected: `BUILD SUCCESS`, all tests pass.

- [ ] **Step 3: Fix any failures, then commit and tag**

If any tests fail, investigate the response with `mvn test -Dtest=<FailingTest>` (remove `-q` to see detailed output) and fix the Quarkus implementation until all tests pass.

```bash
git tag v1.0-quarkus
```
