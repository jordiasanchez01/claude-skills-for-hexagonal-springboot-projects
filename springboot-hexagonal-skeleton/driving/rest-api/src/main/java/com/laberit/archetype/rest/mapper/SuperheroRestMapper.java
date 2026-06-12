package com.laberit.archetype.rest.mapper;

import com.laberit.archetype.domain.model.Superhero;
import com.laberit.archetype.ports.driving.command.CreateSuperheroCommand;
import com.laberit.archetype.rest.generated.model.CreateSuperheroRequest;
import com.laberit.archetype.rest.generated.model.SuperheroResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SuperheroRestMapper {

    CreateSuperheroCommand toCreateSuperheroCommand(CreateSuperheroRequest request);

    SuperheroResponse toSuperheroResponse(Superhero domain);
}
