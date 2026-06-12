package com.laberit.archetype.ports.driven;

import com.laberit.archetype.domain.model.Superhero;

import java.util.List;
import java.util.Optional;

public interface SuperheroRepositoryPort {

    Superhero save(Superhero entity);

    Optional<Superhero> findById(Long id);

    List<Superhero> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);

    void deleteAll();
}
