package org.quarkus.petclinic.vet;

import io.quarkus.cache.CacheResult;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class VetRepository implements PanacheRepositoryBase<Vet, Integer> {

    @CacheResult(cacheName = "vets")
    public List<Vet> findAllVets() {
        return listAll();
    }

}
