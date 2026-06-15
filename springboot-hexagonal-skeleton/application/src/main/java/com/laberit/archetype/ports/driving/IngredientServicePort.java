package com.laberit.archetype.ports.driving;

import com.laberit.archetype.domain.model.Ingredient;
import com.laberit.archetype.ports.driving.command.CreateIngredientCommand;
import com.laberit.archetype.ports.driving.command.DeleteAllIngredientsCommand;
import com.laberit.archetype.ports.driving.command.DeleteIngredientCommand;
import com.laberit.archetype.ports.driving.command.FindAllIngredientsCommand;
import com.laberit.archetype.ports.driving.command.FindIngredientByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdateIngredientCommand;

import java.util.List;

public interface IngredientServicePort {

    Ingredient createIngredient(CreateIngredientCommand command);

    List<Ingredient> findAllIngredients(FindAllIngredientsCommand command);

    Ingredient findIngredientById(FindIngredientByIdCommand command);

    Ingredient updateIngredient(UpdateIngredientCommand command);

    void deleteIngredient(DeleteIngredientCommand command);

    void deleteAllIngredients(DeleteAllIngredientsCommand command);
}
