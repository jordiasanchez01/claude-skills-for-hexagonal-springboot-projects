package com.laberit.archetype.rest.advice;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    public static final String AUTH_ERROR_ATTRIBUTE = "auth_error";
    public static final String AUTH_ERROR_DETAILS_ATTRIBUTE = "auth_error_details";

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        ErrorCatalog catalog = (ErrorCatalog) request.getAttribute(AUTH_ERROR_ATTRIBUTE);
        String details = (String) request.getAttribute(AUTH_ERROR_DETAILS_ATTRIBUTE);

        if (catalog == null) {
            catalog = ErrorCatalog.AUTHENTICATION_REQUIRED;
        }

        GlobalControllerAdvice.ErrorResponse body = new GlobalControllerAdvice.ErrorResponse(
                catalog.getCode(),
                catalog.getMessage(),
                details == null ? Collections.emptyList() : Collections.singletonList(details),
                OffsetDateTime.now()
        );

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
