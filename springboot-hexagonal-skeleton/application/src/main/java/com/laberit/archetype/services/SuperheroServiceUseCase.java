package com.laberit.archetype.services;

import com.laberit.archetype.domain.exception.SuperheroNotFoundException;
import com.laberit.archetype.domain.model.Superhero;
import com.laberit.archetype.ports.driven.SuperheroRepositoryPort;
import com.laberit.archetype.ports.driving.SuperheroServicePort;
import com.laberit.archetype.ports.driving.command.CreateSuperheroCommand;
import com.laberit.archetype.ports.driving.command.DeleteAllSuperheroesCommand;
import com.laberit.archetype.ports.driving.command.DeleteSuperheroCommand;
import com.laberit.archetype.ports.driving.command.FindAllSuperheroesCommand;
import com.laberit.archetype.ports.driving.command.FindSuperheroByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdateSuperheroCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SuperheroServiceUseCase implements SuperheroServicePort {

    private final SuperheroRepositoryPort superheroRepositoryPort;

    @Override
    public Superhero createSuperhero(CreateSuperheroCommand command) {
        Superhero superhero = Superhero.builder()
                .name(command.name())
                .company(command.company())
                .creationYear(command.creationYear())
                .build();
        return superheroRepositoryPort.save(superhero);
    }

    @Override
    public List<Superhero> findAllSuperheroes(FindAllSuperheroesCommand command) {
        return superheroRepositoryPort.findAll();
    }

    @Override
    public Superhero findSuperheroById(FindSuperheroByIdCommand command) {
        return superheroRepositoryPort.findById(command.id())
                .orElseThrow(() -> new SuperheroNotFoundException("Superhero not found with id: " + command.id()));
    }

    @Override
    public Superhero updateSuperhero(UpdateSuperheroCommand command) {
        Superhero existing = superheroRepositoryPort.findById(command.id())
                .orElseThrow(() -> new SuperheroNotFoundException("Superhero not found with id: " + command.id()));
        if (command.name() != null) existing.setName(command.name());
        if (command.company() != null) existing.setCompany(command.company());
        if (command.creationYear() != null) existing.setCreationYear(command.creationYear());
        return superheroRepositoryPort.save(existing);
    }

    @Override
    public void deleteSuperhero(DeleteSuperheroCommand command) {
        if (!superheroRepositoryPort.existsById(command.id())) {
            throw new SuperheroNotFoundException("Superhero not found with id: " + command.id());
        }
        superheroRepositoryPort.deleteById(command.id());
    }

    @Override
    public void deleteAllSuperheroes(DeleteAllSuperheroesCommand command) {
        superheroRepositoryPort.deleteAll();
    }
}
