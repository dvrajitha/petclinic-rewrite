package org.quarkus.petclinic.owner;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class PetTypeRepository implements PanacheRepositoryBase<PetType, Integer> {

    public List<PetType> findAllOrderedByName() {
        return listAll(Sort.ascending("name"));
    }

}
