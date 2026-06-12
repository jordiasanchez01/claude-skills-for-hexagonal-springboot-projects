package com.laberit.archetype.driven.repositories;

import com.laberit.archetype.driven.repositories.models.PetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetJpaRepository extends JpaRepository<PetEntity, Long> {
}
