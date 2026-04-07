package org.quarkus.petclinic.api;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
public record VisitRequest(LocalDate date, @NotBlank String description) {}
