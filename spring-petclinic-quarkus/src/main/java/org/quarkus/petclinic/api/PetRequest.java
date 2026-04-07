package org.quarkus.petclinic.api;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
public record PetRequest(@NotBlank String name, LocalDate birthDate, @NotNull Integer typeId) {}
