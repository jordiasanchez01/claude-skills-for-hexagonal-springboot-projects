package com.laberit.archetype.rest.advice;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalControllerAdvice {

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public ErrorResponse handleGeneric(Exception exception) {
        log.error("Unexpected error", exception);
        return error(ErrorCatalog.INTERNAL_ERROR, Collections.singletonList(exception.getMessage()));
    }

    private ErrorResponse error(ErrorCatalog catalog, List<String> details) {
        return new ErrorResponse(
                catalog.getCode(),
                catalog.getMessage(),
                details,
                OffsetDateTime.now()
        );
    }

    public record ErrorResponse(String code, String message, List<String> details, OffsetDateTime timestamp) {
    }
}
