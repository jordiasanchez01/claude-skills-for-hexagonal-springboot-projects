package com.laberit.archetype.rest.mapper;

import com.laberit.archetype.domain.model.Pet;
import com.laberit.archetype.ports.driving.command.CreatePetCommand;
import com.laberit.archetype.rest.generated.model.CreatePetRequest;
import com.laberit.archetype.rest.generated.model.PetResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PetRestMapper {

    CreatePetCommand toCreatePetCommand(CreatePetRequest request);

    PetResponse toPetResponse(Pet entity);

    List<PetResponse> toPetResponseList(List<Pet> items);
}
