package com.laberit.archetype.ports.driving;

import com.laberit.archetype.domain.model.Superhero;
import com.laberit.archetype.ports.driving.command.CreateSuperheroCommand;
import com.laberit.archetype.ports.driving.command.DeleteAllSuperheroesCommand;
import com.laberit.archetype.ports.driving.command.DeleteSuperheroCommand;
import com.laberit.archetype.ports.driving.command.FindAllSuperheroesCommand;
import com.laberit.archetype.ports.driving.command.FindSuperheroByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdateSuperheroCommand;

import java.util.List;

public interface SuperheroServicePort {

    Superhero createSuperhero(CreateSuperheroCommand command);

    List<Superhero> findAllSuperheroes(FindAllSuperheroesCommand command);

    Superhero findSuperheroById(FindSuperheroByIdCommand command);

    Superhero updateSuperhero(UpdateSuperheroCommand command);

    void deleteSuperhero(DeleteSuperheroCommand command);

    void deleteAllSuperheroes(DeleteAllSuperheroesCommand command);
}
