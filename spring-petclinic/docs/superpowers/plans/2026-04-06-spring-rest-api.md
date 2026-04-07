# Spring REST API Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a JSON REST API (`/api/...`) to the existing Spring PetClinic app without modifying any existing code.

**Architecture:** Five new `@RestController` classes reuse existing repositories directly. Shared DTOs live in a new `api` package. A `@RestControllerAdvice` converts validation and not-found exceptions into a consistent error response shape.

**Tech Stack:** Spring Boot 3.x, Spring MVC, Jackson, Hibernate Validator, JUnit 5, MockMvc, Mockito

---

## File Map

**Create (new files only — no existing files modified):**

```
src/main/java/org/springframework/samples/petclinic/api/
  ErrorResponse.java           record: {status, errors}
  PagedResponse.java           generic record: {content, currentPage, totalPages, totalItems}
  OwnerSummary.java            record: {id, firstName, lastName, address, city, telephone}
  OwnerDetail.java             record: {id, firstName, lastName, address, city, telephone, pets}
  PetDetail.java               record: {id, name, birthDate, type, visits}
  PetTypeDetail.java           record: {id, name}
  VisitDetail.java             record: {id, date, description}
  VetDetail.java               record: {id, firstName, lastName, specialties}
  SpecialtyDetail.java         record: {id, name}
  OwnerRequest.java            record: {firstName, lastName, address, city, telephone} + @Valid annotations
  PetRequest.java              record: {name, birthDate, typeId} + @Valid annotations
  VisitRequest.java            record: {date, description} + @Valid annotations
  ResourceNotFoundException.java  extends RuntimeException
  ApiExceptionHandler.java     @RestControllerAdvice

src/main/java/org/springframework/samples/petclinic/owner/
  OwnerRestController.java     GET /api/owners, GET /api/owners/{id}, POST, PUT
  PetRestController.java       POST /api/owners/{ownerId}/pets, PUT .../pets/{petId}
  VisitRestController.java     POST /api/owners/{ownerId}/pets/{petId}/visits
  PetTypeRestController.java   GET /api/pettypes

src/main/java/org/springframework/samples/petclinic/vet/
  VetRestController.java       GET /api/vets

src/test/java/org/springframework/samples/petclinic/owner/
  OwnerRestControllerTests.java
  PetRestControllerTests.java
  VisitRestControllerTests.java
  PetTypeRestControllerTests.java

src/test/java/org/springframework/samples/petclinic/vet/
  VetRestControllerTests.java
```

**Modify:**
- `src/main/resources/application.properties` — add `spring.jackson.serialization.write-dates-as-timestamps=false`

---

## Task 1: Add Jackson date config and API infrastructure

**Files:**
- Modify: `src/main/resources/application.properties`
- Create: `src/main/java/org/springframework/samples/petclinic/api/ErrorResponse.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/PagedResponse.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/OwnerSummary.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/OwnerDetail.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/PetDetail.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/PetTypeDetail.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/VisitDetail.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/VetDetail.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/SpecialtyDetail.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/OwnerRequest.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/PetRequest.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/VisitRequest.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/ResourceNotFoundException.java`
- Create: `src/main/java/org/springframework/samples/petclinic/api/ApiExceptionHandler.java`

- [ ] **Step 1: Add Jackson date serialization config**

Append to `src/main/resources/application.properties`:
```properties
# REST API
spring.jackson.serialization.write-dates-as-timestamps=false
```

- [ ] **Step 2: Create response DTOs**

`src/main/java/org/springframework/samples/petclinic/api/ErrorResponse.java`:
```java
package org.springframework.samples.petclinic.api;

import java.util.List;

public record ErrorResponse(int status, List<String> errors) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/PagedResponse.java`:
```java
package org.springframework.samples.petclinic.api;

import java.util.List;

public record PagedResponse<T>(List<T> content, int currentPage, int totalPages, long totalItems) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/OwnerSummary.java`:
```java
package org.springframework.samples.petclinic.api;

public record OwnerSummary(Integer id, String firstName, String lastName,
		String address, String city, String telephone) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/VisitDetail.java`:
```java
package org.springframework.samples.petclinic.api;

import java.time.LocalDate;

public record VisitDetail(Integer id, LocalDate date, String description) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/PetTypeDetail.java`:
```java
package org.springframework.samples.petclinic.api;

public record PetTypeDetail(Integer id, String name) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/PetDetail.java`:
```java
package org.springframework.samples.petclinic.api;

import java.time.LocalDate;
import java.util.List;

public record PetDetail(Integer id, String name, LocalDate birthDate,
		PetTypeDetail type, List<VisitDetail> visits) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/OwnerDetail.java`:
```java
package org.springframework.samples.petclinic.api;

import java.util.List;

public record OwnerDetail(Integer id, String firstName, String lastName,
		String address, String city, String telephone, List<PetDetail> pets) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/SpecialtyDetail.java`:
```java
package org.springframework.samples.petclinic.api;

public record SpecialtyDetail(Integer id, String name) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/VetDetail.java`:
```java
package org.springframework.samples.petclinic.api;

import java.util.List;

public record VetDetail(Integer id, String firstName, String lastName,
		List<SpecialtyDetail> specialties) {
}
```

- [ ] **Step 3: Create request DTOs**

`src/main/java/org/springframework/samples/petclinic/api/OwnerRequest.java`:
```java
package org.springframework.samples.petclinic.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OwnerRequest(
		@NotBlank String firstName,
		@NotBlank String lastName,
		@NotBlank String address,
		@NotBlank String city,
		@NotBlank @Pattern(regexp = "\\d{10}", message = "must be a 10-digit number") String telephone) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/PetRequest.java`:
```java
package org.springframework.samples.petclinic.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PetRequest(
		@NotBlank String name,
		LocalDate birthDate,
		@NotNull Integer typeId) {
}
```

`src/main/java/org/springframework/samples/petclinic/api/VisitRequest.java`:
```java
package org.springframework.samples.petclinic.api;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

public record VisitRequest(LocalDate date, @NotBlank String description) {
}
```

- [ ] **Step 4: Create ResourceNotFoundException**

`src/main/java/org/springframework/samples/petclinic/api/ResourceNotFoundException.java`:
```java
package org.springframework.samples.petclinic.api;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}

}
```

- [ ] **Step 5: Create ApiExceptionHandler**

`src/main/java/org/springframework/samples/petclinic/api/ApiExceptionHandler.java`:
```java
package org.springframework.samples.petclinic.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
class ApiExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
		List<String> errors = ex.getBindingResult().getFieldErrors().stream()
			.map(e -> e.getField() + ": " + e.getDefaultMessage())
			.toList();
		return ResponseEntity.badRequest().body(new ErrorResponse(400, errors));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(new ErrorResponse(404, List.of(ex.getMessage())));
	}

}
```

- [ ] **Step 6: Build to verify compilation**

```bash
./mvnw compile -q
```
Expected: `BUILD SUCCESS` with no errors.

- [ ] **Step 7: Commit**

```bash
git add src/main/java/org/springframework/samples/petclinic/api/ src/main/resources/application.properties
git commit -s -m "feat: add API DTOs and exception handler infrastructure"
```

---

## Task 2: PetType REST controller

**Files:**
- Create: `src/main/java/org/springframework/samples/petclinic/owner/PetTypeRestController.java`
- Create: `src/test/java/org/springframework/samples/petclinic/owner/PetTypeRestControllerTests.java`

- [ ] **Step 1: Write the failing test**

`src/test/java/org/springframework/samples/petclinic/owner/PetTypeRestControllerTests.java`:
```java
package org.springframework.samples.petclinic.owner;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.samples.petclinic.api.ApiExceptionHandler;

@WebMvcTest(PetTypeRestController.class)
@Import(ApiExceptionHandler.class)
class PetTypeRestControllerTests {

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	PetTypeRepository petTypeRepository;

	@Test
	void listPetTypes_returnsAllTypes() throws Exception {
		PetType cat = new PetType();
		cat.setId(1);
		cat.setName("cat");
		PetType dog = new PetType();
		dog.setId(2);
		dog.setName("dog");
		given(petTypeRepository.findPetTypes()).willReturn(List.of(cat, dog));

		mockMvc.perform(get("/api/pettypes"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].name").value("cat"))
			.andExpect(jsonPath("$[1].name").value("dog"));
	}

}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./mvnw test -Dtest=PetTypeRestControllerTests -q
```
Expected: FAIL — `PetTypeRestController` not found.

- [ ] **Step 3: Create PetTypeRestController**

`src/main/java/org/springframework/samples/petclinic/owner/PetTypeRestController.java`:
```java
package org.springframework.samples.petclinic.owner;

import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.api.PetTypeDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pettypes")
class PetTypeRestController {

	private final PetTypeRepository petTypeRepository;

	PetTypeRestController(PetTypeRepository petTypeRepository) {
		this.petTypeRepository = petTypeRepository;
	}

	@GetMapping
	ResponseEntity<List<PetTypeDetail>> listPetTypes() {
		List<PetTypeDetail> types = petTypeRepository.findPetTypes().stream()
			.map(t -> new PetTypeDetail(t.getId(), t.getName()))
			.toList();
		return ResponseEntity.ok(types);
	}

}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
./mvnw test -Dtest=PetTypeRestControllerTests -q
```
Expected: `BUILD SUCCESS`, 1 test passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/springframework/samples/petclinic/owner/PetTypeRestController.java \
        src/test/java/org/springframework/samples/petclinic/owner/PetTypeRestControllerTests.java
git commit -s -m "feat: add GET /api/pettypes endpoint"
```

---

## Task 3: Vet REST controller

**Files:**
- Create: `src/main/java/org/springframework/samples/petclinic/vet/VetRestController.java`
- Create: `src/test/java/org/springframework/samples/petclinic/vet/VetRestControllerTests.java`

- [ ] **Step 1: Write the failing test**

`src/test/java/org/springframework/samples/petclinic/vet/VetRestControllerTests.java`:
```java
package org.springframework.samples.petclinic.vet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.samples.petclinic.api.ApiExceptionHandler;

@WebMvcTest(VetRestController.class)
@Import(ApiExceptionHandler.class)
class VetRestControllerTests {

	@Autowired
	MockMvc mockMvc;

	@MockitoBean
	VetRepository vetRepository;

	@Test
	void listVets_returnsAllVets() throws Exception {
		Vet vet = new Vet();
		vet.setId(1);
		vet.setFirstName("James");
		vet.setLastName("Carter");
		Specialty radiology = new Specialty();
		radiology.setId(1);
		radiology.setName("radiology");
		vet.addSpecialty(radiology);

		given(vetRepository.findAll()).willReturn(List.of(vet));

		mockMvc.perform(get("/api/vets"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].firstName").value("James"))
			.andExpect(jsonPath("$[0].lastName").value("Carter"))
			.andExpect(jsonPath("$[0].specialties[0].name").value("radiology"));
	}

}
```

- [ ] **Step 2: Run test to verify it fails**

```bash
./mvnw test -Dtest=VetRestControllerTests -q
```
Expected: FAIL — `VetRestController` not found.

- [ ] **Step 3: Create VetRestController**

`src/main/java/org/springframework/samples/petclinic/vet/VetRestController.java`:
```java
package org.springframework.samples.petclinic.vet;

import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.api.SpecialtyDetail;
import org.springframework.samples.petclinic.api.VetDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vets")
class VetRestController {

	private final VetRepository vetRepository;

	VetRestController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	@GetMapping
	ResponseEntity<List<VetDetail>> listVets() {
		List<VetDetail> vets = vetRepository.findAll().stream()
			.map(vet -> {
				List<SpecialtyDetail> specialties = vet.getSpecialties().stream()
					.map(s -> new SpecialtyDetail(s.getId(), s.getName()))
					.toList();
				return new VetDetail(vet.getId(), vet.getFirstName(), vet.getLastName(), specialties);
			})
			.toList();
		return ResponseEntity.ok(vets);
	}

}
```

- [ ] **Step 4: Run test to verify it passes**

```bash
./mvnw test -Dtest=VetRestControllerTests -q
```
Expected: `BUILD SUCCESS`, 1 test passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/springframework/samples/petclinic/vet/VetRestController.java \
        src/test/java/org/springframework/samples/petclinic/vet/VetRestControllerTests.java
git commit -s -m "feat: add GET /api/vets endpoint"
```

---

## Task 4: Owner REST controller

**Files:**
- Create: `src/main/java/org/springframework/samples/petclinic/owner/OwnerRestController.java`
- Create: `src/test/java/org/springframework/samples/petclinic/owner/OwnerRestControllerTests.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/org/springframework/samples/petclinic/owner/OwnerRestControllerTests.java`:
```java
package org.springframework.samples.petclinic.owner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.samples.petclinic.api.ApiExceptionHandler;

@WebMvcTest(OwnerRestController.class)
@Import(ApiExceptionHandler.class)
class OwnerRestControllerTests {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@MockitoBean
	OwnerRepository owners;

	private Owner createOwner(int id, String firstName, String lastName) {
		Owner o = new Owner();
		o.setId(id);
		o.setFirstName(firstName);
		o.setLastName(lastName);
		o.setAddress("123 Main St");
		o.setCity("Springfield");
		o.setTelephone("6085551234");
		return o;
	}

	@Test
	void listOwners_returnsPagedResponse() throws Exception {
		Owner owner = createOwner(1, "George", "Franklin");
		Page<Owner> page = new PageImpl<>(List.of(owner), PageRequest.of(0, 5), 1);
		given(owners.findByLastNameStartingWith("", PageRequest.of(0, 5))).willReturn(page);

		mockMvc.perform(get("/api/owners").param("page", "1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[0].firstName").value("George"))
			.andExpect(jsonPath("$.currentPage").value(1))
			.andExpect(jsonPath("$.totalPages").value(1))
			.andExpect(jsonPath("$.totalItems").value(1));
	}

	@Test
	void listOwners_withLastName_filtersResults() throws Exception {
		Owner owner = createOwner(1, "George", "Franklin");
		Page<Owner> page = new PageImpl<>(List.of(owner), PageRequest.of(0, 5), 1);
		given(owners.findByLastNameStartingWith("Frank", PageRequest.of(0, 5))).willReturn(page);

		mockMvc.perform(get("/api/owners").param("lastName", "Frank").param("page", "1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content[0].lastName").value("Franklin"));
	}

	@Test
	void getOwner_returnsOwnerDetail() throws Exception {
		Owner owner = createOwner(1, "George", "Franklin");
		given(owners.findById(1)).willReturn(Optional.of(owner));

		mockMvc.perform(get("/api/owners/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.firstName").value("George"))
			.andExpect(jsonPath("$.pets").isArray());
	}

	@Test
	void getOwner_notFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		mockMvc.perform(get("/api/owners/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void createOwner_validRequest_returns201() throws Exception {
		Map<String, String> body = Map.of(
			"firstName", "Betty",
			"lastName", "Davis",
			"address", "638 Cardinal Ave.",
			"city", "Sun Prairie",
			"telephone", "6085551749"
		);
		given(owners.save(any())).willAnswer(inv -> {
			Owner o = inv.getArgument(0);
			o.setId(2);
			return o;
		});

		mockMvc.perform(post("/api/owners")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.firstName").value("Betty"))
			.andExpect(jsonPath("$.id").value(2));
	}

	@Test
	void createOwner_blankFirstName_returns400() throws Exception {
		Map<String, String> body = Map.of(
			"firstName", "",
			"lastName", "Davis",
			"address", "638 Cardinal Ave.",
			"city", "Sun Prairie",
			"telephone", "6085551749"
		);

		mockMvc.perform(post("/api/owners")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.errors").isArray());
	}

	@Test
	void updateOwner_found_returns200() throws Exception {
		Owner existing = createOwner(1, "George", "Franklin");
		given(owners.findById(1)).willReturn(Optional.of(existing));
		given(owners.save(any())).willAnswer(inv -> inv.getArgument(0));

		Map<String, String> body = Map.of(
			"firstName", "George",
			"lastName", "Franklin",
			"address", "110 W. Liberty St.",
			"city", "Madison",
			"telephone", "6085551023"
		);

		mockMvc.perform(put("/api/owners/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void updateOwner_notFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		Map<String, String> body = Map.of(
			"firstName", "George",
			"lastName", "Franklin",
			"address", "110 W. Liberty St.",
			"city", "Madison",
			"telephone", "6085551023"
		);

		mockMvc.perform(put("/api/owners/99")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound());
	}

}
```

- [ ] **Step 2: Run tests to verify they fail**

```bash
./mvnw test -Dtest=OwnerRestControllerTests -q
```
Expected: FAIL — `OwnerRestController` not found.

- [ ] **Step 3: Create OwnerRestController**

`src/main/java/org/springframework/samples/petclinic/owner/OwnerRestController.java`:
```java
package org.springframework.samples.petclinic.owner;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.api.OwnerDetail;
import org.springframework.samples.petclinic.api.OwnerRequest;
import org.springframework.samples.petclinic.api.OwnerSummary;
import org.springframework.samples.petclinic.api.PagedResponse;
import org.springframework.samples.petclinic.api.PetDetail;
import org.springframework.samples.petclinic.api.PetTypeDetail;
import org.springframework.samples.petclinic.api.ResourceNotFoundException;
import org.springframework.samples.petclinic.api.VisitDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/owners")
class OwnerRestController {

	private final OwnerRepository owners;

	OwnerRestController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping
	ResponseEntity<PagedResponse<OwnerSummary>> listOwners(
			@RequestParam(defaultValue = "") String lastName,
			@RequestParam(defaultValue = "1") int page) {
		Page<Owner> result = owners.findByLastNameStartingWith(lastName, PageRequest.of(page - 1, 5));
		List<OwnerSummary> content = result.getContent().stream().map(this::toSummary).toList();
		return ResponseEntity.ok(new PagedResponse<>(content, page, result.getTotalPages(), result.getTotalElements()));
	}

	@GetMapping("/{id}")
	ResponseEntity<OwnerDetail> getOwner(@PathVariable Integer id) {
		Owner owner = owners.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
		return ResponseEntity.ok(toDetail(owner));
	}

	@PostMapping
	ResponseEntity<OwnerDetail> createOwner(@Valid @RequestBody OwnerRequest request,
			UriComponentsBuilder uriBuilder) {
		Owner owner = new Owner();
		applyRequest(owner, request);
		owners.save(owner);
		URI location = uriBuilder.path("/api/owners/{id}").buildAndExpand(owner.getId()).toUri();
		return ResponseEntity.created(location).body(toDetail(owner));
	}

	@PutMapping("/{id}")
	ResponseEntity<OwnerDetail> updateOwner(@PathVariable Integer id,
			@Valid @RequestBody OwnerRequest request) {
		Owner owner = owners.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
		applyRequest(owner, request);
		owners.save(owner);
		return ResponseEntity.ok(toDetail(owner));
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

	private OwnerDetail toDetail(Owner owner) {
		List<PetDetail> pets = owner.getPets().stream().map(this::toPetDetail).toList();
		return new OwnerDetail(owner.getId(), owner.getFirstName(), owner.getLastName(),
				owner.getAddress(), owner.getCity(), owner.getTelephone(), pets);
	}

	private PetDetail toPetDetail(Pet pet) {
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
./mvnw test -Dtest=OwnerRestControllerTests -q
```
Expected: `BUILD SUCCESS`, 7 tests passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/springframework/samples/petclinic/owner/OwnerRestController.java \
        src/test/java/org/springframework/samples/petclinic/owner/OwnerRestControllerTests.java
git commit -s -m "feat: add GET/POST/PUT /api/owners endpoints"
```

---

## Task 5: Pet REST controller

**Files:**
- Create: `src/main/java/org/springframework/samples/petclinic/owner/PetRestController.java`
- Create: `src/test/java/org/springframework/samples/petclinic/owner/PetRestControllerTests.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/org/springframework/samples/petclinic/owner/PetRestControllerTests.java`:
```java
package org.springframework.samples.petclinic.owner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.samples.petclinic.api.ApiExceptionHandler;

@WebMvcTest(PetRestController.class)
@Import(ApiExceptionHandler.class)
class PetRestControllerTests {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@MockitoBean
	OwnerRepository owners;

	@MockitoBean
	PetTypeRepository petTypeRepository;

	private Owner createOwner(int id) {
		Owner o = new Owner();
		o.setId(id);
		o.setFirstName("George");
		o.setLastName("Franklin");
		o.setAddress("123 Main St");
		o.setCity("Springfield");
		o.setTelephone("6085551234");
		return o;
	}

	private PetType createPetType(int id, String name) {
		PetType t = new PetType();
		t.setId(id);
		t.setName(name);
		return t;
	}

	@Test
	void addPet_validRequest_returns201() throws Exception {
		Owner owner = createOwner(1);
		PetType cat = createPetType(1, "cat");
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(petTypeRepository.findById(1)).willReturn(Optional.of(cat));
		given(owners.save(any())).willAnswer(inv -> {
			Owner saved = inv.getArgument(0);
			saved.getPets().forEach(p -> { if (p.getId() == null) p.setId(10); });
			return saved;
		});

		Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", 1);

		mockMvc.perform(post("/api/owners/1/pets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.name").value("Leo"))
			.andExpect(jsonPath("$.type.name").value("cat"));
	}

	@Test
	void addPet_ownerNotFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", 1);

		mockMvc.perform(post("/api/owners/99/pets")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound());
	}

	@Test
	void updatePet_validRequest_returns200() throws Exception {
		Owner owner = createOwner(1);
		Pet existingPet = new Pet();
		existingPet.setId(10);
		existingPet.setName("Leo");
		PetType cat = createPetType(1, "cat");
		existingPet.setType(cat);
		owner.addPet(existingPet);

		PetType dog = createPetType(2, "dog");
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(petTypeRepository.findById(2)).willReturn(Optional.of(dog));
		given(owners.save(any())).willAnswer(inv -> inv.getArgument(0));

		Map<String, Object> body = Map.of("name", "Buddy", "birthDate", "2012-03-01", "typeId", 2);

		mockMvc.perform(put("/api/owners/1/pets/10")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("Buddy"))
			.andExpect(jsonPath("$.type.name").value("dog"));
	}

	@Test
	void updatePet_petNotFound_returns404() throws Exception {
		Owner owner = createOwner(1);
		given(owners.findById(1)).willReturn(Optional.of(owner));

		Map<String, Object> body = Map.of("name", "Buddy", "birthDate", "2012-03-01", "typeId", 1);

		mockMvc.perform(put("/api/owners/1/pets/99")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound());
	}

}
```

- [ ] **Step 2: Run tests to verify they fail**

```bash
./mvnw test -Dtest=PetRestControllerTests -q
```
Expected: FAIL — `PetRestController` not found.

- [ ] **Step 3: Create PetRestController**

`src/main/java/org/springframework/samples/petclinic/owner/PetRestController.java`:
```java
package org.springframework.samples.petclinic.owner;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.api.PetDetail;
import org.springframework.samples.petclinic.api.PetRequest;
import org.springframework.samples.petclinic.api.PetTypeDetail;
import org.springframework.samples.petclinic.api.ResourceNotFoundException;
import org.springframework.samples.petclinic.api.VisitDetail;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/owners/{ownerId}/pets")
class PetRestController {

	private final OwnerRepository owners;

	private final PetTypeRepository petTypeRepository;

	PetRestController(OwnerRepository owners, PetTypeRepository petTypeRepository) {
		this.owners = owners;
		this.petTypeRepository = petTypeRepository;
	}

	@PostMapping
	ResponseEntity<PetDetail> addPet(@PathVariable Integer ownerId,
			@Valid @RequestBody PetRequest request, UriComponentsBuilder uriBuilder) {
		Owner owner = owners.findById(ownerId)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
		PetType type = petTypeRepository.findById(request.typeId())
			.orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
		Pet pet = new Pet();
		pet.setName(request.name());
		pet.setBirthDate(request.birthDate());
		pet.setType(type);
		owner.addPet(pet);
		owners.save(owner);
		URI location = uriBuilder.path("/api/owners/{ownerId}/pets/{petId}")
			.buildAndExpand(ownerId, pet.getId())
			.toUri();
		return ResponseEntity.created(location).body(toPetDetail(pet));
	}

	@PutMapping("/{petId}")
	ResponseEntity<PetDetail> updatePet(@PathVariable Integer ownerId,
			@PathVariable Integer petId, @Valid @RequestBody PetRequest request) {
		Owner owner = owners.findById(ownerId)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new ResourceNotFoundException("Pet not found: " + petId);
		}
		PetType type = petTypeRepository.findById(request.typeId())
			.orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
		pet.setName(request.name());
		pet.setBirthDate(request.birthDate());
		pet.setType(type);
		owners.save(owner);
		return ResponseEntity.ok(toPetDetail(pet));
	}

	private PetDetail toPetDetail(Pet pet) {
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
./mvnw test -Dtest=PetRestControllerTests -q
```
Expected: `BUILD SUCCESS`, 4 tests passed.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/org/springframework/samples/petclinic/owner/PetRestController.java \
        src/test/java/org/springframework/samples/petclinic/owner/PetRestControllerTests.java
git commit -s -m "feat: add POST/PUT /api/owners/{id}/pets endpoints"
```

---

## Task 6: Visit REST controller

**Files:**
- Create: `src/main/java/org/springframework/samples/petclinic/owner/VisitRestController.java`
- Create: `src/test/java/org/springframework/samples/petclinic/owner/VisitRestControllerTests.java`

- [ ] **Step 1: Write the failing tests**

`src/test/java/org/springframework/samples/petclinic/owner/VisitRestControllerTests.java`:
```java
package org.springframework.samples.petclinic.owner;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.samples.petclinic.api.ApiExceptionHandler;

@WebMvcTest(VisitRestController.class)
@Import(ApiExceptionHandler.class)
class VisitRestControllerTests {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	ObjectMapper objectMapper;

	@MockitoBean
	OwnerRepository owners;

	private Owner createOwnerWithPet() {
		Owner o = new Owner();
		o.setId(1);
		o.setFirstName("George");
		o.setLastName("Franklin");
		o.setAddress("123 Main St");
		o.setCity("Springfield");
		o.setTelephone("6085551234");
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Leo");
		o.addPet(pet);
		return o;
	}

	@Test
	void addVisit_validRequest_returns201() throws Exception {
		Owner owner = createOwnerWithPet();
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(owners.save(any())).willAnswer(inv -> {
			Owner saved = inv.getArgument(0);
			saved.getPets().stream()
				.flatMap(p -> p.getVisits().stream())
				.filter(v -> v.getId() == null)
				.forEach(v -> v.setId(100));
			return saved;
		});

		Map<String, String> body = Map.of("date", "2023-06-15", "description", "annual checkup");

		mockMvc.perform(post("/api/owners/1/pets/5/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.description").value("annual checkup"))
			.andExpect(jsonPath("$.date").value("2023-06-15"));
	}

	@Test
	void addVisit_ownerNotFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		Map<String, String> body = Map.of("date", "2023-06-15", "description", "annual checkup");

		mockMvc.perform(post("/api/owners/99/pets/5/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound());
	}

	@Test
	void addVisit_petNotFound_returns404() throws Exception {
		Owner owner = createOwnerWithPet();
		given(owners.findById(1)).willReturn(Optional.of(owner));

		Map<String, String> body = Map.of("date", "2023-06-15", "description", "annual checkup");

		mockMvc.perform(post("/api/owners/1/pets/99/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound());
	}

	@Test
	void addVisit_blankDescription_returns400() throws Exception {
		Map<String, String> body = Map.of("date", "2023-06-15", "description", "");

		mockMvc.perform(post("/api/owners/1/pets/5/visits")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isBadRequest());
	}

}
```

- [ ] **Step 2: Run tests to verify they fail**

```bash
./mvnw test -Dtest=VisitRestControllerTests -q
```
Expected: FAIL — `VisitRestController` not found.

- [ ] **Step 3: Create VisitRestController**

`src/main/java/org/springframework/samples/petclinic/owner/VisitRestController.java`:
```java
package org.springframework.samples.petclinic.owner;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.api.ResourceNotFoundException;
import org.springframework.samples.petclinic.api.VisitDetail;
import org.springframework.samples.petclinic.api.VisitRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/owners/{ownerId}/pets/{petId}/visits")
class VisitRestController {

	private final OwnerRepository owners;

	VisitRestController(OwnerRepository owners) {
		this.owners = owners;
	}

	@PostMapping
	ResponseEntity<VisitDetail> addVisit(@PathVariable Integer ownerId,
			@PathVariable Integer petId, @Valid @RequestBody VisitRequest request) {
		Owner owner = owners.findById(ownerId)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new ResourceNotFoundException("Pet not found: " + petId);
		}
		Visit visit = new Visit();
		visit.setDate(request.date() != null ? request.date() : LocalDate.now());
		visit.setDescription(request.description());
		owner.addVisit(petId, visit);
		owners.save(owner);
		return ResponseEntity.status(HttpStatus.CREATED)
			.body(new VisitDetail(visit.getId(), visit.getDate(), visit.getDescription()));
	}

}
```

- [ ] **Step 4: Run tests to verify they pass**

```bash
./mvnw test -Dtest=VisitRestControllerTests -q
```
Expected: `BUILD SUCCESS`, 4 tests passed.

- [ ] **Step 5: Run all tests to verify nothing is broken**

```bash
./mvnw test -q
```
Expected: `BUILD SUCCESS`, all existing tests still pass.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/org/springframework/samples/petclinic/owner/VisitRestController.java \
        src/test/java/org/springframework/samples/petclinic/owner/VisitRestControllerTests.java
git commit -s -m "feat: add POST /api/owners/{id}/pets/{id}/visits endpoint"
```
