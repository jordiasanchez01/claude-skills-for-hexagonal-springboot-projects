package com.laberit.archetype.services;

import com.laberit.archetype.domain.exception.IngredientAlreadyExistsException;
import com.laberit.archetype.domain.exception.IngredientNotFoundException;
import com.laberit.archetype.domain.model.Ingredient;
import com.laberit.archetype.ports.driven.IngredientRepositoryPort;
import com.laberit.archetype.ports.driving.IngredientServicePort;
import com.laberit.archetype.ports.driving.command.CreateIngredientCommand;
import com.laberit.archetype.ports.driving.command.DeleteAllIngredientsCommand;
import com.laberit.archetype.ports.driving.command.DeleteIngredientCommand;
import com.laberit.archetype.ports.driving.command.FindAllIngredientsCommand;
import com.laberit.archetype.ports.driving.command.FindIngredientByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdateIngredientCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientServiceUseCase implements IngredientServicePort {

    private final IngredientRepositoryPort ingredientRepositoryPort;

    @Override
    public Ingredient createIngredient(CreateIngredientCommand command) {
        Ingredient ingredient = Ingredient.builder()
                .name(command.name())
                .type(command.type())
                .cost(command.cost())
                .calories(command.calories())
                .build();
        return ingredientRepositoryPort.save(ingredient);
    }

    @Override
    public List<Ingredient> findAllIngredients(FindAllIngredientsCommand command) {
        return ingredientRepositoryPort.findAll();
    }

    @Override
    public Ingredient findIngredientById(FindIngredientByIdCommand command) {
        return ingredientRepositoryPort.findById(command.id())
                .orElseThrow(() -> new IngredientNotFoundException("Ingredient not found with id: " + command.id()));
    }

    @Override
    public Ingredient updateIngredient(UpdateIngredientCommand command) {
        Ingredient existing = ingredientRepositoryPort.findById(command.id())
                .orElseThrow(() -> new IngredientNotFoundException("Ingredient not found with id: " + command.id()));
        existing.setName(command.name());
        existing.setType(command.type());
        existing.setCost(command.cost());
        existing.setCalories(command.calories());
        return ingredientRepositoryPort.save(existing);
    }

    @Override
    public void deleteIngredient(DeleteIngredientCommand command) {
        if (!ingredientRepositoryPort.existsById(command.id())) {
            throw new IngredientNotFoundException("Ingredient not found with id: " + command.id());
        }
        ingredientRepositoryPort.deleteById(command.id());
    }

    @Override
    public void deleteAllIngredients(DeleteAllIngredientsCommand command) {
        ingredientRepositoryPort.deleteAll();
    }
}
