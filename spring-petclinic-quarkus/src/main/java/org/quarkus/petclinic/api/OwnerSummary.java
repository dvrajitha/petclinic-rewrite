package org.quarkus.petclinic.api;
public record OwnerSummary(Integer id, String firstName, String lastName,
        String address, String city, String telephone) {}
