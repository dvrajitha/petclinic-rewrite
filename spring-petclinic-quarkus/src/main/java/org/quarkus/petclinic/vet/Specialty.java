package org.quarkus.petclinic.vet;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.NamedEntity;

@Entity
@Table(name = "specialties")
public class Specialty extends NamedEntity {
}
