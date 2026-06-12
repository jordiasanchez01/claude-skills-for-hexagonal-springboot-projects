package com.laberit.archetype.ports.driving;

import com.laberit.archetype.domain.model.Pet;
import com.laberit.archetype.ports.driving.command.CreatePetCommand;
import com.laberit.archetype.ports.driving.command.DeleteAllPetsCommand;
import com.laberit.archetype.ports.driving.command.DeletePetCommand;
import com.laberit.archetype.ports.driving.command.FindAllPetsCommand;
import com.laberit.archetype.ports.driving.command.FindPetByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdatePetCommand;

import java.util.List;

public interface PetServicePort {

    Pet createPet(CreatePetCommand command);

    List<Pet> findAllPets(FindAllPetsCommand command);

    Pet findPetById(FindPetByIdCommand command);

    Pet updatePet(UpdatePetCommand command);

    void deletePet(DeletePetCommand command);

    void deleteAllPets(DeleteAllPetsCommand command);
}
