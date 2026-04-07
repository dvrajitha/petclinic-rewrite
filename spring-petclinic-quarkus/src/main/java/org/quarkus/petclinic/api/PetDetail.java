package org.quarkus.petclinic.api;
import java.time.LocalDate;
import java.util.List;
public record PetDetail(Integer id, String name, LocalDate birthDate,
        PetTypeDetail type, List<VisitDetail> visits) {}
