package com.laberit.archetype.rest.advice;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCatalog {

    AUTHENTICATION_REQUIRED("ERR_AUTH_401_000", "Authentication is required"),
    ACCESS_DENIED("ERR_AUTH_403_001", "Access denied"),
    INTERNAL_ERROR("ERR_INTERNAL_500", "Internal server error"),
    USER_ALREADY_EXISTS("ERR_DOMAIN_409_001", "User already exists"),
    USER_NOT_FOUND("ERR_DOMAIN_404_001", "User not found"),
    INVALID_CREDENTIALS("ERR_AUTH_401_001", "Invalid credentials"),
    INVALID_TOKEN("ERR_AUTH_401_002", "Invalid or expired token"),
    INGREDIENT_NOT_FOUND("ERR_DOMAIN_404_INGREDIENT", "Ingredient not found"),
    INGREDIENT_ALREADY_EXISTS("ERR_DOMAIN_409_INGREDIENT", "Ingredient already exists");

    private final String code;
    private final String message;
}
