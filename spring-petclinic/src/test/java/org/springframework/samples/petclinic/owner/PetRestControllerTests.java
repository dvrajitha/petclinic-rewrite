/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import tools.jackson.databind.ObjectMapper;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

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
			saved.getPets().forEach(p -> {
				if (p.getId() == null)
					p.setId(10);
			});
			return saved;
		});

		Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", 1);

		mockMvc
			.perform(post("/api/owners/1/pets").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(header().string("Location", containsString("/api/owners/1/pets/10")))
			.andExpect(jsonPath("$.name").value("Leo"))
			.andExpect(jsonPath("$.type.name").value("cat"));
	}

	@Test
	void addPet_ownerNotFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", 1);

		mockMvc
			.perform(post("/api/owners/99/pets").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void addPet_petTypeNotFound_returns404() throws Exception {
		Owner owner = createOwner(1);
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(petTypeRepository.findById(99)).willReturn(Optional.empty());

		Map<String, Object> body = Map.of("name", "Leo", "birthDate", "2010-09-07", "typeId", 99);

		mockMvc
			.perform(post("/api/owners/1/pets").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void addPet_blankName_returns400() throws Exception {
		Map<String, Object> body = Map.of("name", "", "birthDate", "2010-09-07", "typeId", 1);

		mockMvc
			.perform(post("/api/owners/1/pets").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.errors").isArray());
	}

	@Test
	void updatePet_validRequest_returns200() throws Exception {
		Owner owner = createOwner(1);
		Pet existingPet = new Pet();
		existingPet.setId(10);
		existingPet.setName("Leo");
		PetType cat = createPetType(1, "cat");
		existingPet.setType(cat);
		// Use getPets().add() directly because addPet() skips pets that already have an
		// id (isNew() guard)
		owner.getPets().add(existingPet);

		PetType dog = createPetType(2, "dog");
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(petTypeRepository.findById(2)).willReturn(Optional.of(dog));
		given(owners.save(any())).willAnswer(inv -> inv.getArgument(0));

		Map<String, Object> body = Map.of("name", "Buddy", "birthDate", "2012-03-01", "typeId", 2);

		mockMvc
			.perform(put("/api/owners/1/pets/10").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.name").value("Buddy"))
			.andExpect(jsonPath("$.type.name").value("dog"));
	}

	@Test
	void updatePet_petNotFound_returns404() throws Exception {
		Owner owner = createOwner(1);
		given(owners.findById(1)).willReturn(Optional.of(owner));

		Map<String, Object> body = Map.of("name", "Buddy", "birthDate", "2012-03-01", "typeId", 1);

		mockMvc
			.perform(put("/api/owners/1/pets/99").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

}
