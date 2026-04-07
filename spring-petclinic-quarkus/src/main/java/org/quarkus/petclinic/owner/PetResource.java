package org.quarkus.petclinic.owner;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.time.LocalDate;

@Path("/owners/{ownerId}/pets")
@Produces(MediaType.TEXT_HTML)
public class PetResource {

    @Location("pets/createOrUpdatePetForm") @Inject Template createOrUpdatePetForm;
    @Inject OwnerRepository ownerRepository;
    @Inject PetTypeRepository petTypeRepository;

    @GET
    @Path("/new")
    public TemplateInstance newForm(@PathParam("ownerId") Integer ownerId) {
        return createOrUpdatePetForm
            .data("owner", ownerRepository.findById(ownerId))
            .data("pet", new Pet())
            .data("types", petTypeRepository.findAllOrderedByName());
    }

    @POST
    @Path("/new")
    @Transactional
    public Response create(@PathParam("ownerId") Integer ownerId,
            @FormParam("name") String name,
            @FormParam("birthDate") String birthDate,
            @FormParam("type.id") Integer typeId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        PetType type = petTypeRepository.findById(typeId);
        Pet pet = new Pet();
        pet.setName(name);
        pet.setBirthDate(LocalDate.parse(birthDate));
        pet.setType(type);
        owner.addPet(pet);
        ownerRepository.persist(owner);
        return Response.seeOther(URI.create("/owners/" + ownerId)).build();
    }

    @GET
    @Path("/{petId}/edit")
    public TemplateInstance editForm(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        return createOrUpdatePetForm
            .data("owner", owner)
            .data("pet", owner.getPet(petId))
            .data("types", petTypeRepository.findAllOrderedByName());
    }

    @POST
    @Path("/{petId}/edit")
    @Transactional
    public Response update(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId,
            @FormParam("name") String name,
            @FormParam("birthDate") String birthDate,
            @FormParam("type.id") Integer typeId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        Pet pet = owner.getPet(petId);
        pet.setName(name);
        pet.setBirthDate(LocalDate.parse(birthDate));
        pet.setType(petTypeRepository.findById(typeId));
        return Response.seeOther(URI.create("/owners/" + ownerId)).build();
    }

}
