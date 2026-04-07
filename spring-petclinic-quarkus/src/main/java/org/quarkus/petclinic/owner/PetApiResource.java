package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.quarkus.petclinic.api.PetDetail;
import org.quarkus.petclinic.api.PetRequest;
import org.quarkus.petclinic.api.ResourceNotFoundException;

import java.net.URI;

@Path("/api/owners/{ownerId}/pets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PetApiResource {

    @Inject
    OwnerRepository ownerRepository;

    @Inject
    PetTypeRepository petTypeRepository;

    @Inject
    OwnerApiResource ownerApiResource;

    @POST
    @Transactional
    public Response addPet(@PathParam("ownerId") Integer ownerId,
            @Valid PetRequest request, @Context UriInfo uriInfo) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        PetType type = petTypeRepository.findByIdOptional(request.typeId())
            .orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
        Pet pet = new Pet();
        pet.setName(request.name());
        pet.setBirthDate(request.birthDate());
        pet.setType(type);
        owner.addPet(pet);
        ownerRepository.persist(owner);
        ownerRepository.flush();
        URI location = uriInfo.getAbsolutePathBuilder().path(pet.getId().toString()).build();
        return Response.created(location).entity(ownerApiResource.toPetDetail(pet)).build();
    }

    @PUT
    @Path("/{petId}")
    @Transactional
    public Response updatePet(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId, @Valid PetRequest request) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + ownerId));
        Pet pet = owner.getPet(petId);
        if (pet == null) throw new ResourceNotFoundException("Pet not found: " + petId);
        PetType type = petTypeRepository.findByIdOptional(request.typeId())
            .orElseThrow(() -> new ResourceNotFoundException("PetType not found: " + request.typeId()));
        pet.setName(request.name());
        pet.setBirthDate(request.birthDate());
        pet.setType(type);
        return Response.ok(ownerApiResource.toPetDetail(pet)).build();
    }

}
