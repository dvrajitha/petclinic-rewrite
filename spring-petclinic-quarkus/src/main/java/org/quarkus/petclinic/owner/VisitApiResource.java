package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.quarkus.petclinic.api.ResourceNotFoundException;
import org.quarkus.petclinic.api.VisitDetail;
import org.quarkus.petclinic.api.VisitRequest;

import java.time.LocalDate;

@Path("/api/owners/{ownerId}/pets/{petId}/visits")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class VisitApiResource {

    @Inject
    OwnerRepository ownerRepository;

    @POST
    @Transactional
    public Response addVisit(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId, @Valid VisitRequest request) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        Pet pet = owner.getPet(petId);
        if (pet == null) throw new ResourceNotFoundException("Pet not found: " + petId);
        Visit visit = new Visit();
        visit.setDate(request.date() != null ? request.date() : LocalDate.now());
        visit.setDescription(request.description());
        owner.addVisit(petId, visit);
        ownerRepository.persist(owner);
        ownerRepository.flush();
        return Response.status(Response.Status.CREATED)
            .entity(new VisitDetail(visit.getId(), visit.getDate(), visit.getDescription()))
            .build();
    }

}
