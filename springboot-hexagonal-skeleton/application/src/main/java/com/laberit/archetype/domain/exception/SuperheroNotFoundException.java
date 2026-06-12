package com.laberit.archetype.domain.exception;

public class SuperheroNotFoundException extends RuntimeException {

    public SuperheroNotFoundException(String message) {
        super(message);
    }

    public SuperheroNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
