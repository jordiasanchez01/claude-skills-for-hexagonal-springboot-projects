package com.laberit.archetype.domain.exception;

public class PetAlreadyExistsException extends RuntimeException {

    public PetAlreadyExistsException(String message) {
        super(message);
    }

    public PetAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
