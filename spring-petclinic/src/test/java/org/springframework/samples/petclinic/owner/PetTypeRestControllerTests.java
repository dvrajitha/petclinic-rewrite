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

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.length()").value(2))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].name").value("cat"))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].name").value("dog"));
	}

	@Test
	void listPetTypes_whenNoneExist_returnsEmptyArray() throws Exception {
		given(petTypeRepository.findPetTypes()).willReturn(List.of());

		mockMvc.perform(get("/api/pettypes")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

}
