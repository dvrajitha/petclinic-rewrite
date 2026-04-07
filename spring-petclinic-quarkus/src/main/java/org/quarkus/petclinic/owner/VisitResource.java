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

@Path("/owners/{ownerId}/pets/{petId}/visits")
@Produces(MediaType.TEXT_HTML)
public class VisitResource {

    @Location("pets/createOrUpdateVisitForm") @Inject Template createOrUpdateVisitForm;
    @Inject OwnerRepository ownerRepository;

    @GET
    @Path("/new")
    public TemplateInstance newForm(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        return createOrUpdateVisitForm
            .data("owner", owner)
            .data("pet", owner.getPet(petId));
    }

    @POST
    @Path("/new")
    @Transactional
    public Response create(@PathParam("ownerId") Integer ownerId,
            @PathParam("petId") Integer petId,
            @FormParam("date") String date,
            @FormParam("description") String description) {
        Owner owner = ownerRepository.findByIdOptional(ownerId)
            .orElseThrow(() -> new RuntimeException("Owner not found"));
        Visit visit = new Visit();
        visit.setDate(date != null && !date.isEmpty() ? LocalDate.parse(date) : LocalDate.now());
        visit.setDescription(description);
        owner.addVisit(petId, visit);
        ownerRepository.persist(owner);
        return Response.seeOther(URI.create("/owners/" + ownerId)).build();
    }

}
