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
		List<VetDetail> vets = vetRepository.findAll().stream().map(vet -> {
			List<SpecialtyDetail> specialties = vet.getSpecialties()
				.stream()
				.map(s -> new SpecialtyDetail(s.getId(), s.getName()))
				.toList();
			return new VetDetail(vet.getId(), vet.getFirstName(), vet.getLastName(), specialties);
		}).toList();
		return ResponseEntity.ok(vets);
	}

}
