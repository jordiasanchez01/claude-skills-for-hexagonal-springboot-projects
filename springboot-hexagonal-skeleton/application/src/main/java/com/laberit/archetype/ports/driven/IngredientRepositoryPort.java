package com.laberit.archetype.ports.driven;

import com.laberit.archetype.domain.model.Ingredient;

import java.util.List;
import java.util.Optional;

public interface IngredientRepositoryPort {

    Ingredient save(Ingredient entity);

    Optional<Ingredient> findById(Long id);

    List<Ingredient> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);

    void deleteAll();
}
