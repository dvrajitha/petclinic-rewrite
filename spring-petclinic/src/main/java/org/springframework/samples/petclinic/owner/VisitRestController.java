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

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.api.ResourceNotFoundException;
import org.springframework.samples.petclinic.api.VisitDetail;
import org.springframework.samples.petclinic.api.VisitRequest;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/owners/{ownerId}/pets/{petId}/visits")
class VisitRestController {

	private final OwnerRepository owners;

	VisitRestController(OwnerRepository owners) {
		this.owners = owners;
	}

	@PostMapping
	ResponseEntity<VisitDetail> addVisit(@PathVariable Integer ownerId, @PathVariable Integer petId,
			@Valid @RequestBody VisitRequest request, UriComponentsBuilder uriBuilder) {
		Owner owner = owners.findById(ownerId)
			.orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new ResourceNotFoundException("Pet not found: " + petId);
		}
		Visit visit = new Visit();
		if (request.date() != null) {
			visit.setDate(request.date());
		}
		visit.setDescription(request.description());
		owner.addVisit(petId, visit);
		Owner savedOwner = owners.save(owner);
		Visit savedVisit = savedOwner.getPets()
			.stream()
			.filter(p -> p.getId().equals(petId))
			.findFirst()
			.orElseThrow(() -> new ResourceNotFoundException("Pet not found: " + petId))
			.getVisits()
			.stream()
			.filter(v -> v.getDescription().equals(request.description()))
			.findFirst()
			.orElseThrow(() -> new ResourceNotFoundException("Visit not found after save"));
		URI location = uriBuilder.path("/api/owners/{ownerId}/pets/{petId}/visits/{visitId}")
			.buildAndExpand(ownerId, petId, savedVisit.getId())
			.toUri();
		return ResponseEntity.created(location)
			.body(new VisitDetail(savedVisit.getId(), savedVisit.getDate(), savedVisit.getDescription()));
	}

}
