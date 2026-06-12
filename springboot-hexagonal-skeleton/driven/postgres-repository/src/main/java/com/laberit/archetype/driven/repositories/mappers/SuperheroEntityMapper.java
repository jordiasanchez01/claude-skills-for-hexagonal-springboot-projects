package com.laberit.archetype.driven.repositories.mappers;

import com.laberit.archetype.domain.model.Superhero;
import com.laberit.archetype.driven.repositories.models.SuperheroEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SuperheroEntityMapper {

    Superhero toDomain(SuperheroEntity entity);

    SuperheroEntity toEntity(Superhero domain);
}
