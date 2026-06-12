package com.laberit.archetype.driven.repositories.mappers;

import com.laberit.archetype.domain.model.Pet;
import com.laberit.archetype.driven.repositories.models.PetEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PetEntityMapper {

    Pet toDomain(PetEntity entity);

    PetEntity toEntity(Pet domain);
}
