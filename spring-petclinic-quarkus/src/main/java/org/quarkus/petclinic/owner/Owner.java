package org.quarkus.petclinic.owner;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.quarkus.petclinic.model.Person;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "owners")
public class Owner extends Person {

    @Column
    @NotBlank
    private String address;

    @Column
    @NotBlank
    private String city;

    @Column
    @NotBlank
    @Pattern(regexp = "\\d{10}", message = "must be a 10-digit number")
    private String telephone;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id")
    @OrderBy("name")
    private final List<Pet> pets = new ArrayList<>();

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public List<Pet> getPets() { return pets; }

    public void addPet(Pet pet) {
        if (pet.isNew()) {
            pets.add(pet);
        }
    }

    public Pet getPet(Integer id) {
        return pets.stream()
            .filter(p -> !p.isNew() && Objects.equals(p.getId(), id))
            .findFirst().orElse(null);
    }

    public Pet getPet(String name) {
        return pets.stream()
            .filter(p -> p.getName() != null && p.getName().equalsIgnoreCase(name))
            .findFirst().orElse(null);
    }

    public void addVisit(Integer petId, Visit visit) {
        Pet pet = getPet(petId);
        if (pet == null) throw new IllegalArgumentException("Invalid Pet id: " + petId);
        pet.addVisit(visit);
    }

}
