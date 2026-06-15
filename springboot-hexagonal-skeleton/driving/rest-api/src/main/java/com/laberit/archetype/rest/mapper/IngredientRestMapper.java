package com.laberit.archetype.rest.mapper;

import com.laberit.archetype.domain.model.Ingredient;
import com.laberit.archetype.ports.driving.command.CreateIngredientCommand;
import com.laberit.archetype.rest.generated.model.CreateIngredientRequest;
import com.laberit.archetype.rest.generated.model.IngredientResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface IngredientRestMapper {

    CreateIngredientCommand toCreateIngredientCommand(CreateIngredientRequest request);

    IngredientResponse toIngredientResponse(Ingredient ingredient);

    List<IngredientResponse> toIngredientResponseList(List<Ingredient> items);
}
