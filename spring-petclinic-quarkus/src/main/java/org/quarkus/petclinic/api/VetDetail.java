package org.quarkus.petclinic.api;
import java.util.List;
public record VetDetail(Integer id, String firstName, String lastName,
        List<SpecialtyDetail> specialties) {}
