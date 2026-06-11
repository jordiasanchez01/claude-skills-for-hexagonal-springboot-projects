package com.laberit.archetype.rest.adapter;

import com.laberit.archetype.ports.driving.AuthServicePort;
import com.laberit.archetype.rest.generated.api.AuthApi;
import com.laberit.archetype.rest.generated.model.AuthTokenResponse;
import com.laberit.archetype.rest.generated.model.LoginRequest;
import com.laberit.archetype.rest.generated.model.RefreshTokenRequest;
import com.laberit.archetype.rest.generated.model.RegisterRequest;
import com.laberit.archetype.rest.mapper.AuthRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthRestAdapter implements AuthApi {

    private final AuthServicePort authServicePort;
    private final AuthRestMapper mapper;

    @Override
    public ResponseEntity<AuthTokenResponse> register(RegisterRequest registerRequest) {
        return ResponseEntity.ok(mapper.toAuthTokenResponse(
                authServicePort.register(mapper.toRegisterUserCommand(registerRequest))));
    }

    @Override
    public ResponseEntity<AuthTokenResponse> login(LoginRequest loginRequest) {
        return ResponseEntity.ok(mapper.toAuthTokenResponse(
                authServicePort.login(mapper.toLoginCommand(loginRequest))));
    }

    @Override
    public ResponseEntity<AuthTokenResponse> refresh(RefreshTokenRequest refreshTokenRequest) {
        return ResponseEntity.ok(mapper.toAuthTokenResponse(
                authServicePort.refresh(mapper.toRefreshTokenCommand(refreshTokenRequest))));
    }
}
