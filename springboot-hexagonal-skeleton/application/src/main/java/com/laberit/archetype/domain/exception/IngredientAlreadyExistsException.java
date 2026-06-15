package com.laberit.archetype.domain.exception;

public class IngredientAlreadyExistsException extends RuntimeException {

    public IngredientAlreadyExistsException(String message) {
        super(message);
    }

    public IngredientAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
