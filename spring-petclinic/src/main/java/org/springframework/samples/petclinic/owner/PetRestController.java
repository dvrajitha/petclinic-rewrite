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

import java.net.URI;
import java.util.List;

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
	ResponseEntity<PetDetail> addPet(@PathVariable Integer ownerId, @Valid @RequestBody PetRequest request,
			UriComponentsBuilder uriBuilder) {
		Owner owner = owners.findById(ownerId)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
		PetType type = petTypeRepository.findById(request.typeId())
			.orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
		Pet pet = new Pet();
		pet.setName(request.name());
		pet.setBirthDate(request.birthDate());
		pet.setType(type);
		owner.addPet(pet);
		Owner savedOwner = owners.save(owner);
		Pet savedPet = savedOwner.getPets()
			.stream()
			.filter(p -> p.getName().equals(request.name()) && request.birthDate().equals(p.getBirthDate()))
			.findFirst()
			.orElseThrow(() -> new ResourceNotFoundException("Pet not found after save"));
		URI location = uriBuilder.path("/api/owners/{ownerId}/pets/{petId}")
			.buildAndExpand(ownerId, savedPet.getId())
			.toUri();
		return ResponseEntity.created(location).body(toPetDetail(savedPet));
	}

	@PutMapping("/{petId}")
	ResponseEntity<PetDetail> updatePet(@PathVariable Integer ownerId, @PathVariable Integer petId,
			@Valid @RequestBody PetRequest request) {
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
		List<VisitDetail> visits = pet.getVisits()
			.stream()
			.map(v -> new VisitDetail(v.getId(), v.getDate(), v.getDescription()))
			.toList();
		return new PetDetail(pet.getId(), pet.getName(), pet.getBirthDate(), typeDetail, visits);
	}

}
