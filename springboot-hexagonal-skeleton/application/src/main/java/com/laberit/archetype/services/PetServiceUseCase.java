package com.laberit.archetype.services;

import com.laberit.archetype.domain.exception.PetNotFoundException;
import com.laberit.archetype.domain.model.Pet;
import com.laberit.archetype.ports.driven.PetRepositoryPort;
import com.laberit.archetype.ports.driving.PetServicePort;
import com.laberit.archetype.ports.driving.command.CreatePetCommand;
import com.laberit.archetype.ports.driving.command.DeleteAllPetsCommand;
import com.laberit.archetype.ports.driving.command.DeletePetCommand;
import com.laberit.archetype.ports.driving.command.FindAllPetsCommand;
import com.laberit.archetype.ports.driving.command.FindPetByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdatePetCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PetServiceUseCase implements PetServicePort {

    private final PetRepositoryPort petRepositoryPort;

    @Override
    public Pet createPet(CreatePetCommand command) {
        Pet entity = Pet.builder()
            .name(command.name())
            .species(command.species())
            .birthYear(command.birthYear())
            .owner(command.owner())
            .build();
        return petRepositoryPort.save(entity);
    }

    @Override
    public List<Pet> findAllPets(FindAllPetsCommand command) {
        return petRepositoryPort.findAll();
    }

    @Override
    public Pet findPetById(FindPetByIdCommand command) {
        return petRepositoryPort.findById(command.id())
            .orElseThrow(() -> new PetNotFoundException("Pet not found with id: " + command.id()));
    }

    @Override
    public Pet updatePet(UpdatePetCommand command) {
        Pet existing = petRepositoryPort.findById(command.id())
            .orElseThrow(() -> new PetNotFoundException("Pet not found with id: " + command.id()));
        if (command.name() != null) existing.setName(command.name());
        if (command.species() != null) existing.setSpecies(command.species());
        if (command.birthYear() != null) existing.setBirthYear(command.birthYear());
        if (command.owner() != null) existing.setOwner(command.owner());
        return petRepositoryPort.save(existing);
    }

    @Override
    public void deletePet(DeletePetCommand command) {
        petRepositoryPort.findById(command.id())
            .orElseThrow(() -> new PetNotFoundException("Pet not found with id: " + command.id()));
        petRepositoryPort.deleteById(command.id());
    }

    @Override
    public void deleteAllPets(DeleteAllPetsCommand command) {
        petRepositoryPort.deleteAll();
    }
}
