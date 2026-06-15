package com.laberit.archetype.rest.adapter;

import com.laberit.archetype.ports.driving.IngredientServicePort;
import com.laberit.archetype.ports.driving.command.DeleteAllIngredientsCommand;
import com.laberit.archetype.ports.driving.command.DeleteIngredientCommand;
import com.laberit.archetype.ports.driving.command.FindAllIngredientsCommand;
import com.laberit.archetype.ports.driving.command.FindIngredientByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdateIngredientCommand;
import com.laberit.archetype.rest.generated.api.IngredientApi;
import com.laberit.archetype.rest.generated.model.CreateIngredientRequest;
import com.laberit.archetype.rest.generated.model.IngredientResponse;
import com.laberit.archetype.rest.generated.model.UpdateIngredientRequest;
import com.laberit.archetype.rest.mapper.IngredientRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class IngredientRestAdapter implements IngredientApi {

    private final IngredientServicePort ingredientServicePort;
    private final IngredientRestMapper ingredientRestMapper;

    @Override
    public ResponseEntity<IngredientResponse> createIngredient(CreateIngredientRequest createIngredientRequest) {
        IngredientResponse response = ingredientRestMapper.toIngredientResponse(
                ingredientServicePort.createIngredient(
                        ingredientRestMapper.toCreateIngredientCommand(createIngredientRequest)));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<List<IngredientResponse>> findAllIngredients() {
        List<IngredientResponse> response = ingredientRestMapper.toIngredientResponseList(
                ingredientServicePort.findAllIngredients(new FindAllIngredientsCommand()));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<IngredientResponse> findIngredientById(Long id) {
        IngredientResponse response = ingredientRestMapper.toIngredientResponse(
                ingredientServicePort.findIngredientById(new FindIngredientByIdCommand(id)));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<IngredientResponse> updateIngredient(Long id, UpdateIngredientRequest updateIngredientRequest) {
        IngredientResponse response = ingredientRestMapper.toIngredientResponse(
                ingredientServicePort.updateIngredient(new UpdateIngredientCommand(
                        id,
                        updateIngredientRequest.getName(),
                        updateIngredientRequest.getType(),
                        updateIngredientRequest.getCost(),
                        updateIngredientRequest.getCalories())));
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> deleteIngredient(Long id) {
        ingredientServicePort.deleteIngredient(new DeleteIngredientCommand(id));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteAllIngredients() {
        ingredientServicePort.deleteAllIngredients(new DeleteAllIngredientsCommand());
        return ResponseEntity.noContent().build();
    }
}
