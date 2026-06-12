package com.laberit.archetype.rest.adapter;

import com.laberit.archetype.ports.driving.AuthServicePort;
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
    private final AuthRestMapper mapper;

    @Override
    public ResponseEntity<AuthTokenResponse> register(RegisterRequest registerRequest) {
        AuthTokenResponse response = mapper.toAuthTokenResponse(
            authServicePort.registerUser(mapper.toRegisterUserCommand(registerRequest))
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    public ResponseEntity<AuthTokenResponse> login(LoginRequest loginRequest) {
        AuthTokenResponse response = mapper.toAuthTokenResponse(
            authServicePort.login(mapper.toLoginCommand(loginRequest))
        );
        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<AuthTokenResponse> refresh(RefreshTokenRequest refreshTokenRequest) {
        AuthTokenResponse response = mapper.toAuthTokenResponse(
            authServicePort.refreshToken(mapper.toRefreshTokenCommand(refreshTokenRequest))
        );
        return ResponseEntity.ok(response);
    }
}
