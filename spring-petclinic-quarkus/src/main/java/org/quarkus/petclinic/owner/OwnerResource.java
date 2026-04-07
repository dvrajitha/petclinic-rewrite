package org.quarkus.petclinic.owner;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.util.List;

@Path("/owners")
@Produces(MediaType.TEXT_HTML)
public class OwnerResource {

    private static final int PAGE_SIZE = 5;

    @Location("owners/findOwners") @Inject Template findOwners;
    @Location("owners/ownersList") @Inject Template ownersList;
    @Location("owners/ownerDetails") @Inject Template ownerDetails;
    @Location("owners/createOrUpdateOwnerForm") @Inject Template createOrUpdateOwnerForm;

    @Inject OwnerRepository ownerRepository;

    @GET
    @Path("/find")
    public TemplateInstance findForm() {
        return findOwners.instance();
    }

    @GET
    public Response search(@QueryParam("lastName") @DefaultValue("") String lastName,
            @QueryParam("page") @DefaultValue("1") int page) {
        List<Owner> results = ownerRepository.findByLastNameStartingWith(lastName, page - 1, PAGE_SIZE);
        if (results.size() == 1) {
            return Response.seeOther(URI.create("/owners/" + results.get(0).getId())).build();
        }
        long total = ownerRepository.countByLastNameStartingWith(lastName);
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);
        return Response.ok(ownersList.data("owners", results)
            .data("currentPage", page)
            .data("totalPages", totalPages)
            .data("totalItems", total)).build();
    }

    @GET
    @Path("/{id}")
    public TemplateInstance show(@PathParam("id") Integer id) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Owner not found: " + id));
        return ownerDetails.data("owner", owner);
    }

    @GET
    @Path("/new")
    public TemplateInstance newForm() {
        return createOrUpdateOwnerForm.data("owner", new Owner());
    }

    @POST
    @Path("/new")
    @Transactional
    public Response create(@FormParam("firstName") String firstName,
            @FormParam("lastName") String lastName,
            @FormParam("address") String address,
            @FormParam("city") String city,
            @FormParam("telephone") String telephone) {
        Owner owner = new Owner();
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setAddress(address);
        owner.setCity(city);
        owner.setTelephone(telephone);
        ownerRepository.persist(owner);
        return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
    }

    @GET
    @Path("/{id}/edit")
    public TemplateInstance editForm(@PathParam("id") Integer id) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Owner not found: " + id));
        return createOrUpdateOwnerForm.data("owner", owner);
    }

    @POST
    @Path("/{id}/edit")
    @Transactional
    public Response update(@PathParam("id") Integer id,
            @FormParam("firstName") String firstName,
            @FormParam("lastName") String lastName,
            @FormParam("address") String address,
            @FormParam("city") String city,
            @FormParam("telephone") String telephone) {
        Owner owner = ownerRepository.findByIdOptional(id)
            .orElseThrow(() -> new RuntimeException("Owner not found: " + id));
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setAddress(address);
        owner.setCity(city);
        owner.setTelephone(telephone);
        return Response.seeOther(URI.create("/owners/" + id)).build();
    }

}
