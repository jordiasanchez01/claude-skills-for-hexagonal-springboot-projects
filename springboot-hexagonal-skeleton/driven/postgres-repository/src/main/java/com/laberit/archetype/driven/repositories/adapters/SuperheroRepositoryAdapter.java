package com.laberit.archetype.driven.repositories.adapters;

import com.laberit.archetype.domain.model.Superhero;
import com.laberit.archetype.driven.repositories.SuperheroJpaRepository;
import com.laberit.archetype.driven.repositories.mappers.SuperheroEntityMapper;
import com.laberit.archetype.ports.driven.SuperheroRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SuperheroRepositoryAdapter implements SuperheroRepositoryPort {

    private final SuperheroJpaRepository jpaRepository;
    private final SuperheroEntityMapper mapper;

    @Override
    public Superhero save(Superhero entity) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(entity)));
    }

    @Override
    public Optional<Superhero> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Superhero> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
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
