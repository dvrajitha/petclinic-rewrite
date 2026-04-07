package org.quarkus.petclinic.api;
import java.util.List;
public record ErrorResponse(int status, List<String> errors) {}
