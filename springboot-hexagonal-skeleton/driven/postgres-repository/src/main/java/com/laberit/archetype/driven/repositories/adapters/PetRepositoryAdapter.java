package com.laberit.archetype.driven.repositories.adapters;

import com.laberit.archetype.domain.model.Pet;
import com.laberit.archetype.driven.repositories.PetJpaRepository;
import com.laberit.archetype.driven.repositories.mappers.PetEntityMapper;
import com.laberit.archetype.ports.driven.PetRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PetRepositoryAdapter implements PetRepositoryPort {

    private final PetJpaRepository jpaRepository;
    private final PetEntityMapper mapper;

    @Override
    public Pet save(Pet entity) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(entity)));
    }

    @Override
    public Optional<Pet> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Pet> findAll() {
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
