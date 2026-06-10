package com.laberit.archetype.ports.driving;

import com.laberit.archetype.domain.model.ApplicationStatus;

public interface ApplicationStatusServicePort {

    ApplicationStatus currentStatus();
}
