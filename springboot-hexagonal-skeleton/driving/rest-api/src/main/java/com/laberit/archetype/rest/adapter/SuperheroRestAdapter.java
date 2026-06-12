package com.laberit.archetype.rest.adapter;

import com.laberit.archetype.ports.driving.SuperheroServicePort;
import com.laberit.archetype.ports.driving.command.DeleteAllSuperheroesCommand;
import com.laberit.archetype.ports.driving.command.DeleteSuperheroCommand;
import com.laberit.archetype.ports.driving.command.FindAllSuperheroesCommand;
import com.laberit.archetype.ports.driving.command.FindSuperheroByIdCommand;
import com.laberit.archetype.ports.driving.command.UpdateSuperheroCommand;
import com.laberit.archetype.rest.generated.api.SuperheroApi;
import com.laberit.archetype.rest.generated.model.CreateSuperheroRequest;
import com.laberit.archetype.rest.generated.model.SuperheroResponse;
import com.laberit.archetype.rest.generated.model.UpdateSuperheroRequest;
import com.laberit.archetype.rest.mapper.SuperheroRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SuperheroRestAdapter implements SuperheroApi {

    private final SuperheroServicePort superheroServicePort;
    private final SuperheroRestMapper superheroRestMapper;

    @Override
    public ResponseEntity<SuperheroResponse> createSuperhero(CreateSuperheroRequest createSuperheroRequest) {
        SuperheroResponse response = superheroRestMapper.toSuperheroResponse(
                superheroServicePort.createSuperhero(superheroRestMapper.toCreateSuperheroCommand(createSuperheroRequest))
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<List<SuperheroResponse>> findAllSuperheroes() {
        List<SuperheroResponse> response = superheroServicePort.findAllSuperheroes(new FindAllSuperheroesCommand())
                .stream().map(superheroRestMapper::toSuperheroResponse).toList();
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<SuperheroResponse> findSuperheroById(Long id) {
        SuperheroResponse response = superheroRestMapper.toSuperheroResponse(
                superheroServicePort.findSuperheroById(new FindSuperheroByIdCommand(id))
        );
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<SuperheroResponse> updateSuperhero(Long id, UpdateSuperheroRequest updateSuperheroRequest) {
        UpdateSuperheroCommand command = new UpdateSuperheroCommand(
                id,
                updateSuperheroRequest.getName(),
                updateSuperheroRequest.getCompany(),
                updateSuperheroRequest.getCreationYear()
        );
        SuperheroResponse response = superheroRestMapper.toSuperheroResponse(
                superheroServicePort.updateSuperhero(command)
        );
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<Void> deleteSuperhero(Long id) {
        superheroServicePort.deleteSuperhero(new DeleteSuperheroCommand(id));
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> deleteAllSuperheroes() {
        superheroServicePort.deleteAllSuperheroes(new DeleteAllSuperheroesCommand());
        return ResponseEntity.noContent().build();
    }
}
