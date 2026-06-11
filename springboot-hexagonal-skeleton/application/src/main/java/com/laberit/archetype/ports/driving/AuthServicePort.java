package com.laberit.archetype.ports.driving;

import com.laberit.archetype.domain.model.AuthToken;
import com.laberit.archetype.ports.driving.command.LoginCommand;
import com.laberit.archetype.ports.driving.command.RefreshTokenCommand;
import com.laberit.archetype.ports.driving.command.RegisterUserCommand;

public interface AuthServicePort {
    AuthToken register(RegisterUserCommand command);
    AuthToken login(LoginCommand command);
    AuthToken refresh(RefreshTokenCommand command);
}
