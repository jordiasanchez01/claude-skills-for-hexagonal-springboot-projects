package com.laberit.archetype.driven.repositories;

import com.laberit.archetype.driven.repositories.models.SuperheroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SuperheroJpaRepository extends JpaRepository<SuperheroEntity, Long> {

    Optional<SuperheroEntity> findByName(String name);

    boolean existsByName(String name);
}
