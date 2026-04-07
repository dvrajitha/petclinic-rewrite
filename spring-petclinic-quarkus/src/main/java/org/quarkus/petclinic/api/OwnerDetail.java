package org.quarkus.petclinic.api;
import java.util.List;
public record OwnerDetail(Integer id, String firstName, String lastName,
        String address, String city, String telephone, List<PetDetail> pets) {}
