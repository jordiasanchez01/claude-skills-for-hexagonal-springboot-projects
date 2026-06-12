package com.laberit.archetype.rest.adapter;

import com.laberit.archetype.ports.driving.PetServicePort;
import com.laberit.archetype.ports.driving.command.DeleteAllPetsCommand;
import com.laberit.archetype.ports.driving.command.DeletePetCommand;
import com.laberit.archetype.ports.driving.command.FindAllPetsCommand;
import com.laberit.archetype.ports.driving.command.FindPetByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdatePetCommand;
import com.laberit.archetype.rest.generated.api.PetApi;
import com.laberit.archetype.rest.generated.model.CreatePetRequest;
import com.laberit.archetype.rest.generated.model.PetResponse;
import com.laberit.archetype.rest.generated.model.UpdatePetRequest;
import com.laberit.archetype.rest.mapper.PetRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PetRestAdapter implements PetApi {

    private final PetServicePort petServicePort;
    private final PetRestMapper mapper;

    @Override
    public ResponseEntity<PetResponse> createPet(CreatePetRequest createPetRequest) {
        PetResponse response = mapper.toPetResponse(
            petServicePort.createPet(mapper.toCreatePetCommand(createPetRequest))
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<List<PetResponse>> findAllPets() {
        return ResponseEntity.ok(
            mapper.toPetResponseList(petServicePort.findAllPets(new FindAllPetsCommand()))
        );
    }

    @Override
    public ResponseEntity<PetResponse> findPetById(Long id) {
        return ResponseEntity.ok(
            mapper.toPetResponse(petServicePort.findPetById(new FindPetByIdCommand(id)))
        );
    }

    @Override
    public ResponseEntity<PetResponse> updatePet(Long id, UpdatePetRequest updatePetRequest) {
        UpdatePetCommand command = new UpdatePetCommand(
            id,
            updatePetRequest.getName(),
            updatePetRequest.getSpecies(),
            updatePetRequest.getBirthYear(),
            updatePetRequest.getOwner()
        );
        return ResponseEntity.ok(mapper.toPetResponse(petServicePort.updatePet(command)));
    }

    @Override
    public ResponseEntity<Void> deletePet(Long id) {
        petServicePort.deletePet(new DeletePetCommand(id));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteAllPets() {
        petServicePort.deleteAllPets(new DeleteAllPetsCommand());
        return ResponseEntity.noContent().build();
    }
}
