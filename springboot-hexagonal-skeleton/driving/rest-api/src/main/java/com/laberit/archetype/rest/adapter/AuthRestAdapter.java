package com.laberit.archetype.rest.adapter;

import com.laberit.archetype.domain.model.AuthToken;
import com.laberit.archetype.ports.driving.AuthServicePort;
import com.laberit.archetype.ports.driving.command.LoginCommand;
import com.laberit.archetype.ports.driving.command.RegisterUserCommand;
import com.laberit.archetype.rest.generated.api.AuthApi;
import com.laberit.archetype.rest.generated.model.AuthTokenResponse;
import com.laberit.archetype.rest.generated.model.LoginRequest;
import com.laberit.archetype.rest.generated.model.RefreshTokenRequest;
import com.laberit.archetype.rest.generated.model.RegisterRequest;
import com.laberit.archetype.rest.mapper.AuthRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthRestAdapter implements AuthApi {

    private final AuthServicePort authServicePort;
    private final AuthRestMapper authRestMapper;

    @Override
    public ResponseEntity<AuthTokenResponse> register(RegisterRequest registerRequest) {
        RegisterUserCommand command = authRestMapper.toRegisterUserCommand(registerRequest);
        authServicePort.registerUser(command);
        AuthToken token = authServicePort.login(new LoginCommand(command.username(), command.password()));
        return ResponseEntity.status(HttpStatus.CREATED).body(authRestMapper.toAuthTokenResponse(token));
    }

    @Override
    public ResponseEntity<AuthTokenResponse> login(LoginRequest loginRequest) {
        AuthToken token = authServicePort.login(authRestMapper.toLoginCommand(loginRequest));
        return ResponseEntity.ok(authRestMapper.toAuthTokenResponse(token));
    }

    @Override
    public ResponseEntity<AuthTokenResponse> refresh(RefreshTokenRequest refreshTokenRequest) {
        AuthToken token = authServicePort.refreshToken(authRestMapper.toRefreshTokenCommand(refreshTokenRequest));
        return ResponseEntity.ok(authRestMapper.toAuthTokenResponse(token));
    }
}
