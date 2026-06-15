package com.laberit.archetype.rest.advice;

import com.laberit.archetype.domain.exception.IngredientAlreadyExistsException;
import com.laberit.archetype.domain.exception.IngredientNotFoundException;
import com.laberit.archetype.domain.exception.InvalidCredentialsException;
import com.laberit.archetype.domain.exception.InvalidTokenException;
import com.laberit.archetype.domain.exception.UserAlreadyExistsException;
import com.laberit.archetype.domain.exception.UserNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalControllerAdvice {

    public record ErrorResponse(String code, String message, List<String> details, OffsetDateTime timestamp) {
    }

    private ErrorResponse error(ErrorCatalog catalog, List<String> details) {
        return new ErrorResponse(catalog.getCode(), catalog.getMessage(), details, OffsetDateTime.now());
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ErrorResponse handleGeneric(Exception exception) {
        log.error("Unhandled exception", exception);
        return error(ErrorCatalog.INTERNAL_ERROR, List.of(exception.getMessage()));
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(UserAlreadyExistsException.class)
    public ErrorResponse handleUserAlreadyExists(UserAlreadyExistsException ex) {
        return error(ErrorCatalog.USER_ALREADY_EXISTS, List.of(ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(UserNotFoundException.class)
    public ErrorResponse handleUserNotFound(UserNotFoundException ex) {
        return error(ErrorCatalog.USER_NOT_FOUND, List.of(ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(InvalidCredentialsException.class)
    public ErrorResponse handleInvalidCredentials(InvalidCredentialsException ex) {
        return error(ErrorCatalog.INVALID_CREDENTIALS, List.of(ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(InvalidTokenException.class)
    public ErrorResponse handleInvalidToken(InvalidTokenException ex) {
        return error(ErrorCatalog.INVALID_TOKEN, List.of(ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(IngredientNotFoundException.class)
    public ErrorResponse handleIngredientNotFound(IngredientNotFoundException ex) {
        return error(ErrorCatalog.INGREDIENT_NOT_FOUND, List.of(ex.getMessage()));
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(IngredientAlreadyExistsException.class)
    public ErrorResponse handleIngredientAlreadyExists(IngredientAlreadyExistsException ex) {
        return error(ErrorCatalog.INGREDIENT_ALREADY_EXISTS, List.of(ex.getMessage()));
    }
}
