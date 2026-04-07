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
package org.springframework.samples.petclinic.vet;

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
			.andExpect(content().contentType(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].firstName").value("James"))
			.andExpect(jsonPath("$[0].lastName").value("Carter"))
			.andExpect(jsonPath("$[0].specialties[0].id").value(1))
			.andExpect(jsonPath("$[0].specialties[0].name").value("radiology"));
	}

	@Test
	void listVets_whenNoneExist_returnsEmptyArray() throws Exception {
		given(vetRepository.findAll()).willReturn(List.of());

		mockMvc.perform(get("/api/vets")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
	}

}
