package org.quarkus.petclinic.owner;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.quarkus.petclinic.api.PetTypeDetail;

import java.util.List;

@Path("/api/pettypes")
@Produces(MediaType.APPLICATION_JSON)
public class PetTypeApiResource {

    @Inject
    PetTypeRepository petTypeRepository;

    @GET
    public Response listPetTypes() {
        List<PetTypeDetail> types = petTypeRepository.findAllOrderedByName().stream()
            .map(t -> new PetTypeDetail(t.getId(), t.getName()))
            .toList();
        return Response.ok(types).build();
    }

}
