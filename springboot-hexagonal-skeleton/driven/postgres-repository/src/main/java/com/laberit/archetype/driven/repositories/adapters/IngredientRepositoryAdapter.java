package com.laberit.archetype.driven.repositories.adapters;

import com.laberit.archetype.domain.model.Ingredient;
import com.laberit.archetype.driven.repositories.IngredientJpaRepository;
import com.laberit.archetype.driven.repositories.mappers.IngredientEntityMapper;
import com.laberit.archetype.ports.driven.IngredientRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class IngredientRepositoryAdapter implements IngredientRepositoryPort {

    private final IngredientJpaRepository jpaRepository;
    private final IngredientEntityMapper mapper;

    @Override
    public Ingredient save(Ingredient entity) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(entity)));
    }

    @Override
    public Optional<Ingredient> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Ingredient> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }
}
