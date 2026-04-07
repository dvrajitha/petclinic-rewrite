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

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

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
		// Use getPets().add() directly because addPet() skips pets that already have an
		// id (isNew() guard)
		o.getPets().add(pet);
		return o;
	}

	@Test
	void addVisit_validRequest_returns201() throws Exception {
		Owner owner = createOwnerWithPet();
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(owners.save(any())).willAnswer(inv -> {
			Owner saved = inv.getArgument(0);
			saved.getPets()
				.stream()
				.flatMap(p -> p.getVisits().stream())
				.filter(v -> v.getId() == null)
				.forEach(v -> v.setId(100));
			return saved;
		});

		Map<String, String> body = Map.of("date", "2023-06-15", "description", "annual checkup");

		mockMvc
			.perform(post("/api/owners/1/pets/5/visits").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(header().string("Location", containsString("/api/owners/1/pets/5/visits/100")))
			.andExpect(jsonPath("$.id").value(100))
			.andExpect(jsonPath("$.description").value("annual checkup"))
			.andExpect(jsonPath("$.date").value("2023-06-15"));
	}

	@Test
	void addVisit_ownerNotFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		Map<String, String> body = Map.of("date", "2023-06-15", "description", "annual checkup");

		mockMvc
			.perform(post("/api/owners/99/pets/5/visits").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void addVisit_petNotFound_returns404() throws Exception {
		Owner owner = createOwnerWithPet();
		given(owners.findById(1)).willReturn(Optional.of(owner));

		Map<String, String> body = Map.of("date", "2023-06-15", "description", "annual checkup");

		mockMvc
			.perform(post("/api/owners/1/pets/99/visits").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void addVisit_withoutDate_defaultsToToday() throws Exception {
		Owner owner = createOwnerWithPet();
		given(owners.findById(1)).willReturn(Optional.of(owner));
		given(owners.save(any())).willAnswer(inv -> {
			Owner saved = inv.getArgument(0);
			saved.getPets()
				.stream()
				.flatMap(p -> p.getVisits().stream())
				.filter(v -> v.getId() == null)
				.forEach(v -> v.setId(101));
			return saved;
		});

		Map<String, String> body = Map.of("description", "routine checkup");

		mockMvc
			.perform(post("/api/owners/1/pets/5/visits").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.date").value(java.time.LocalDate.now().toString()))
			.andExpect(jsonPath("$.description").value("routine checkup"));
	}

	@Test
	void addVisit_blankDescription_returns400() throws Exception {
		Map<String, String> body = Map.of("date", "2023-06-15", "description", "");

		mockMvc
			.perform(post("/api/owners/1/pets/5/visits").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.errors").isArray());
	}

}
