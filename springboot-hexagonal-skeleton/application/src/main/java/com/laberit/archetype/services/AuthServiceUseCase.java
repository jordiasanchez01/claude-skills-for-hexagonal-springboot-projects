package com.laberit.archetype.services;

import com.laberit.archetype.domain.model.AuthToken;
import com.laberit.archetype.ports.driven.PasswordEncoderPort;
import com.laberit.archetype.ports.driven.UserRepositoryPort;
import com.laberit.archetype.ports.driven.token.TokenGeneratorPort;
import com.laberit.archetype.ports.driving.AuthServicePort;
import com.laberit.archetype.ports.driving.command.LoginCommand;
import com.laberit.archetype.ports.driving.command.RefreshTokenCommand;
import com.laberit.archetype.ports.driving.command.RegisterUserCommand;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceUseCase implements AuthServicePort {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoderPort passwordEncoderPort;
    private final TokenGeneratorPort tokenGeneratorPort;

    @Override
    public AuthToken register(RegisterUserCommand command) {
        throw new UnsupportedOperationException("TODO: implement register");
    }

    @Override
    public AuthToken login(LoginCommand command) {
        throw new UnsupportedOperationException("TODO: implement login");
    }

    @Override
    public AuthToken refresh(RefreshTokenCommand command) {
        throw new UnsupportedOperationException("TODO: implement refresh");
    }
}
