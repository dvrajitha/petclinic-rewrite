package org.quarkus.petclinic.vet;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import org.quarkus.petclinic.model.Person;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "vets")
public class Vet extends Person {

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "vet_specialties",
        joinColumns = @JoinColumn(name = "vet_id"),
        inverseJoinColumns = @JoinColumn(name = "specialty_id"))
    private Set<Specialty> specialties = new HashSet<>();

    public List<Specialty> getSpecialties() {
        return specialties.stream()
            .sorted(Comparator.comparing(Specialty::getName))
            .collect(Collectors.toList());
    }

    public void addSpecialty(Specialty specialty) {
        specialties.add(specialty);
    }

    public int getNrOfSpecialties() {
        return specialties.size();
    }

}
