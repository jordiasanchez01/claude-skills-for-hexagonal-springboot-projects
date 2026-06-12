package com.laberit.archetype.domain.exception;

public class SuperheroAlreadyExistsException extends RuntimeException {

    public SuperheroAlreadyExistsException(String message) {
        super(message);
    }

    public SuperheroAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
