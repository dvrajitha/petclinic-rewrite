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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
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
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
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
		Map<String, String> body = Map.of("firstName", "Betty", "lastName", "Davis", "address", "638 Cardinal Ave.",
				"city", "Sun Prairie", "telephone", "6085551749");
		given(owners.save(any())).willAnswer(inv -> {
			Owner o = inv.getArgument(0);
			o.setId(2);
			return o;
		});

		mockMvc
			.perform(post("/api/owners").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isCreated())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.firstName").value("Betty"))
			.andExpect(jsonPath("$.id").value(2))
			.andExpect(header().string("Location", containsString("/api/owners/2")));
	}

	@Test
	void createOwner_blankFirstName_returns400() throws Exception {
		Map<String, String> body = Map.of("firstName", "", "lastName", "Davis", "address", "638 Cardinal Ave.", "city",
				"Sun Prairie", "telephone", "6085551749");

		mockMvc
			.perform(post("/api/owners").contentType(MediaType.APPLICATION_JSON)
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

		Map<String, String> body = Map.of("firstName", "George", "lastName", "Franklin", "address",
				"110 W. Liberty St.", "city", "Madison", "telephone", "6085551023");

		mockMvc
			.perform(put("/api/owners/1").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	void updateOwner_notFound_returns404() throws Exception {
		given(owners.findById(99)).willReturn(Optional.empty());

		Map<String, String> body = Map.of("firstName", "George", "lastName", "Franklin", "address",
				"110 W. Liberty St.", "city", "Madison", "telephone", "6085551023");

		mockMvc
			.perform(put("/api/owners/99").contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(body)))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void listOwners_withPageZero_treatsAsPageOne() throws Exception {
		Owner owner = createOwner(1, "George", "Franklin");
		Page<Owner> page = new PageImpl<>(List.of(owner), PageRequest.of(0, 5), 1);
		given(owners.findByLastNameStartingWith("", PageRequest.of(0, 5))).willReturn(page);

		mockMvc.perform(get("/api/owners").param("page", "0"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.currentPage").value(1));
	}

	@Test
	void listOwners_whenNoneExist_returnsEmptyPage() throws Exception {
		Page<Owner> page = new PageImpl<>(List.of(), PageRequest.of(0, 5), 0);
		given(owners.findByLastNameStartingWith("", PageRequest.of(0, 5))).willReturn(page);

		mockMvc.perform(get("/api/owners").param("page", "1"))
			.andExpect(status().isOk())
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.content").isEmpty())
			.andExpect(jsonPath("$.totalItems").value(0));
	}

}
