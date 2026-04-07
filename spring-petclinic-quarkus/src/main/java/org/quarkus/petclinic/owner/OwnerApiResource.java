package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.quarkus.petclinic.api.OwnerDetail;
import org.quarkus.petclinic.api.OwnerRequest;
import org.quarkus.petclinic.api.OwnerSummary;
import org.quarkus.petclinic.api.PagedResponse;
import org.quarkus.petclinic.api.PetDetail;
import org.quarkus.petclinic.api.PetTypeDetail;
import org.quarkus.petclinic.api.ResourceNotFoundException;
import org.quarkus.petclinic.api.VisitDetail;

import java.net.URI;
import java.util.List;

@Path("/api/owners")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OwnerApiResource {

    private static final int PAGE_SIZE = 5;

    @Inject
    OwnerRepository ownerRepository;

    @GET
    public Response listOwners(
            @QueryParam("lastName") @DefaultValue("") String lastName,
            @QueryParam("page") @DefaultValue("1") int page) {
        List<Owner> owners = ownerRepository.findByLastNameStartingWith(lastName, page - 1, PAGE_SIZE);
        long total = ownerRepository.countByLastNameStartingWith(lastName);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        List<OwnerSummary> content = owners.stream().map(this::toSummary).toList();
        return Response.ok(new PagedResponse<>(content, page, totalPages, total)).build();
    }

    @GET
    @Path("/{id}")
    public Response getOwner(@PathParam("id") Integer id) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
        return Response.ok(toDetail(owner)).build();
    }

    @POST
    @Transactional
    public Response createOwner(@Valid OwnerRequest request, @Context UriInfo uriInfo) {
        Owner owner = new Owner();
        applyRequest(owner, request);
        ownerRepository.persist(owner);
        URI location = uriInfo.getAbsolutePathBuilder().path(owner.getId().toString()).build();
        return Response.created(location).entity(toDetail(owner)).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateOwner(@PathParam("id") Integer id, @Valid OwnerRequest request) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new ResourceNotFoundException("Owner not found: " + id));
        applyRequest(owner, request);
        return Response.ok(toDetail(owner)).build();
    }

    private void applyRequest(Owner owner, OwnerRequest request) {
        owner.setFirstName(request.firstName());
        owner.setLastName(request.lastName());
        owner.setAddress(request.address());
        owner.setCity(request.city());
        owner.setTelephone(request.telephone());
    }

    private OwnerSummary toSummary(Owner owner) {
        return new OwnerSummary(owner.getId(), owner.getFirstName(), owner.getLastName(),
            owner.getAddress(), owner.getCity(), owner.getTelephone());
    }

    OwnerDetail toDetail(Owner owner) {
        List<PetDetail> pets = owner.getPets().stream().map(this::toPetDetail).toList();
        return new OwnerDetail(owner.getId(), owner.getFirstName(), owner.getLastName(),
            owner.getAddress(), owner.getCity(), owner.getTelephone(), pets);
    }

    PetDetail toPetDetail(Pet pet) {
        PetTypeDetail typeDetail = pet.getType() != null
            ? new PetTypeDetail(pet.getType().getId(), pet.getType().getName()) : null;
        List<VisitDetail> visits = pet.getVisits().stream()
            .map(v -> new VisitDetail(v.getId(), v.getDate(), v.getDescription()))
            .toList();
        return new PetDetail(pet.getId(), pet.getName(), pet.getBirthDate(), typeDetail, visits);
    }

}
