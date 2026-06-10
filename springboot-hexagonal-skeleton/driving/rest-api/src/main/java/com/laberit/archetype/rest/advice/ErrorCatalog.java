package com.laberit.archetype.rest.advice;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCatalog {
    AUTHENTICATION_REQUIRED("ERR_AUTH_401_000", "Authentication is required"),
    ACCESS_DENIED("ERR_AUTH_403_001", "Access denied"),
    INTERNAL_ERROR("ERR_INTERNAL_500", "Internal server error");

    private final String code;
    private final String message;
}
