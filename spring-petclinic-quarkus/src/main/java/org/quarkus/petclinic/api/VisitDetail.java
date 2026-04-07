package org.quarkus.petclinic.api;
import java.time.LocalDate;
public record VisitDetail(Integer id, LocalDate date, String description) {}
