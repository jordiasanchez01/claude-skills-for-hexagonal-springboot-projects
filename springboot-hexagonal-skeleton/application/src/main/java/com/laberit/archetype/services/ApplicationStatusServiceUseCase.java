package com.laberit.archetype.services;

import com.laberit.archetype.domain.model.ApplicationStatus;
import com.laberit.archetype.ports.driving.ApplicationStatusServicePort;
import org.springframework.stereotype.Service;

@Service
public class ApplicationStatusServiceUseCase implements ApplicationStatusServicePort {

    @Override
    public ApplicationStatus currentStatus() {
        return new ApplicationStatus("UP");
    }
}
