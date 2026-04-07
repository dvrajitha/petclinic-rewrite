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

@RestController
@RequestMapping("/api/owners")
class OwnerRestController {

	private final OwnerRepository owners;

	OwnerRestController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GetMapping
	ResponseEntity<PagedResponse<OwnerSummary>> listOwners(@RequestParam(defaultValue = "") String lastName,
			@RequestParam(defaultValue = "1") int page) {
		int safePage = Math.max(1, page);
		Page<Owner> result = this.owners.findByLastNameStartingWith(lastName, PageRequest.of(safePage - 1, 5));
		List<OwnerSummary> content = result.getContent().stream().map(this::toSummary).toList();
		return ResponseEntity
			.ok(new PagedResponse<>(content, safePage, result.getTotalPages(), result.getTotalElements()));
	}

	@GetMapping("/{id}")
	ResponseEntity<OwnerDetail> getOwner(@PathVariable Integer id) {
		Owner owner = this.owners.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
		return ResponseEntity.ok(toDetail(owner));
	}

	@PostMapping
	ResponseEntity<OwnerDetail> createOwner(@Valid @RequestBody OwnerRequest request, UriComponentsBuilder uriBuilder) {
		Owner owner = new Owner();
		applyRequest(owner, request);
		this.owners.save(owner);
		URI location = uriBuilder.path("/api/owners/{id}").buildAndExpand(owner.getId()).toUri();
		return ResponseEntity.created(location).body(toDetail(owner));
	}

	@PutMapping("/{id}")
	ResponseEntity<OwnerDetail> updateOwner(@PathVariable Integer id, @Valid @RequestBody OwnerRequest request) {
		Owner owner = this.owners.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
		applyRequest(owner, request);
		this.owners.save(owner);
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
		return new OwnerSummary(owner.getId(), owner.getFirstName(), owner.getLastName(), owner.getAddress(),
				owner.getCity(), owner.getTelephone());
	}

	private OwnerDetail toDetail(Owner owner) {
		List<PetDetail> pets = owner.getPets().stream().map(this::toPetDetail).toList();
		return new OwnerDetail(owner.getId(), owner.getFirstName(), owner.getLastName(), owner.getAddress(),
				owner.getCity(), owner.getTelephone(), pets);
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
