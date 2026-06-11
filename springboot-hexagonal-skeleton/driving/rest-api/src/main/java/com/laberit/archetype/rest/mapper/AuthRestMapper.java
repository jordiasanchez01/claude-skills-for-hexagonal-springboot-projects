package com.laberit.archetype.rest.mapper;

import com.laberit.archetype.domain.model.AuthToken;
import com.laberit.archetype.ports.driving.command.LoginCommand;
import com.laberit.archetype.ports.driving.command.RefreshTokenCommand;
import com.laberit.archetype.ports.driving.command.RegisterUserCommand;
import com.laberit.archetype.rest.generated.model.AuthTokenResponse;
import com.laberit.archetype.rest.generated.model.LoginRequest;
import com.laberit.archetype.rest.generated.model.RefreshTokenRequest;
import com.laberit.archetype.rest.generated.model.RegisterRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthRestMapper {

    RegisterUserCommand toRegisterUserCommand(RegisterRequest request);

    LoginCommand toLoginCommand(LoginRequest request);

    RefreshTokenCommand toRefreshTokenCommand(RefreshTokenRequest request);

    AuthTokenResponse toAuthTokenResponse(AuthToken authToken);
}
