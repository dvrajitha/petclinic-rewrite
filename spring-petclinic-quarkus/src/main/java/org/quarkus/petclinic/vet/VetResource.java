package org.quarkus.petclinic.vet;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/vets.html")
@Produces(MediaType.TEXT_HTML)
public class VetResource {

    @Location("vets/vetList") @Inject Template vetList;
    @Inject VetRepository vetRepository;

    @GET
    public TemplateInstance list(@QueryParam("page") @DefaultValue("1") int page) {
        return vetList.data("vets", vetRepository.findAllVets())
            .data("currentPage", page);
    }

}
