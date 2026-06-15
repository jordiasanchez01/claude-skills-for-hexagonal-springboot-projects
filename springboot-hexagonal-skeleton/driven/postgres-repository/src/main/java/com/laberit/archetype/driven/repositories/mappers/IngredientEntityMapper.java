package com.laberit.archetype.driven.repositories.mappers;

import com.laberit.archetype.domain.model.Ingredient;
import com.laberit.archetype.driven.repositories.models.IngredientEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface IngredientEntityMapper {

    Ingredient toDomain(IngredientEntity entity);

    IngredientEntity toEntity(Ingredient domain);
}
