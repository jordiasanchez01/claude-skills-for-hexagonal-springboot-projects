package com.laberit.archetype.driven.repositories;

import com.laberit.archetype.driven.repositories.models.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IngredientJpaRepository extends JpaRepository<IngredientEntity, Long> {

    Optional<IngredientEntity> findByName(String name);

    boolean existsByName(String name);
}
