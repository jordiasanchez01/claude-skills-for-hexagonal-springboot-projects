package com.laberit.archetype.ports.driven;

import com.laberit.archetype.domain.model.Pet;

import java.util.List;
import java.util.Optional;

public interface PetRepositoryPort {

    Pet save(Pet entity);

    Optional<Pet> findById(Long id);

    List<Pet> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);

    void deleteAll();
}
