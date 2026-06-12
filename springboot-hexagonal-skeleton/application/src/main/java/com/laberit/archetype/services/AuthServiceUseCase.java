package com.laberit.archetype.services;

import com.laberit.archetype.domain.exception.InvalidCredentialsException;
import com.laberit.archetype.domain.exception.InvalidTokenException;
import com.laberit.archetype.domain.exception.UserAlreadyExistsException;
import com.laberit.archetype.domain.model.AuthToken;
import com.laberit.archetype.domain.model.User;
import com.laberit.archetype.ports.driven.PasswordEncoderPort;
import com.laberit.archetype.ports.driven.UserRepositoryPort;
import com.laberit.archetype.ports.driven.token.TokenGeneratorPort;
import com.laberit.archetype.ports.driven.token.TokenValidatorPort;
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
    private final TokenValidatorPort tokenValidatorPort;

    @Override
    public AuthToken registerUser(RegisterUserCommand command) {
        if (userRepositoryPort.existsByUsername(command.username())) {
            throw new UserAlreadyExistsException("Username already exists: " + command.username());
        }
        if (userRepositoryPort.existsByEmail(command.email())) {
            throw new UserAlreadyExistsException("Email already exists: " + command.email());
        }

        User user = User.builder()
                .username(command.username())
                .email(command.email())
                .passwordHash(passwordEncoderPort.encode(command.password()))
                .enabled(true)
                .build();

        userRepositoryPort.save(user);

        return buildAuthToken(command.username());
    }

    @Override
    public AuthToken login(LoginCommand command) {
        User user = userRepositoryPort.findByUsername(command.username())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username or password"));

        if (!user.isEnabled()) {
            throw new InvalidCredentialsException("Account is disabled");
        }

        if (!passwordEncoderPort.matches(command.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }

        return buildAuthToken(user.getUsername());
    }

    @Override
    public AuthToken refreshToken(RefreshTokenCommand command) {
        if (!tokenValidatorPort.validateToken(command.refreshToken())) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        String username = tokenValidatorPort.extractUsername(command.refreshToken());

        userRepositoryPort.findByUsername(username)
                .filter(User::isEnabled)
                .orElseThrow(() -> new InvalidTokenException("User not found or account disabled"));

        return buildAuthToken(username);
    }

    private AuthToken buildAuthToken(String username) {
        return new AuthToken(
                tokenGeneratorPort.generateAccessToken(username),
                tokenGeneratorPort.generateRefreshToken(username),
                tokenGeneratorPort.getAccessExpirationMs() / 1000
        );
    }
}
