package org.quarkus.petclinic.owner;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.NamedEntity;

@Entity
@Table(name = "types")
public class PetType extends NamedEntity {
}
