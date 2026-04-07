package org.quarkus.petclinic.owner;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

    public List<Owner> findByLastNameStartingWith(String lastName, int page, int pageSize) {
        return find("lastName like ?1", lastName + "%")
            .page(page, pageSize)
            .list();
    }

    public long countByLastNameStartingWith(String lastName) {
        return count("lastName like ?1", lastName + "%");
    }

}
