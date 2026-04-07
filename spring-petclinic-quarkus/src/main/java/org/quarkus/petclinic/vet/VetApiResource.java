package org.quarkus.petclinic.vet;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.quarkus.petclinic.api.SpecialtyDetail;
import org.quarkus.petclinic.api.VetDetail;

import java.util.List;

@Path("/api/vets")
@Produces(MediaType.APPLICATION_JSON)
public class VetApiResource {

    @Inject
    VetRepository vetRepository;

    @GET
    public Response listVets() {
        List<VetDetail> vets = vetRepository.findAllVets().stream()
            .map(vet -> {
                List<SpecialtyDetail> specialties = vet.getSpecialties().stream()
                    .map(s -> new SpecialtyDetail(s.getId(), s.getName()))
                    .toList();
                return new VetDetail(vet.getId(), vet.getFirstName(), vet.getLastName(), specialties);
            })
            .toList();
        return Response.ok(vets).build();
    }

}
