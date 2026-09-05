package org.example.presentation.controller;

import org.example.domain.exception.DomainValidationException;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.exception.UpstreamServiceUnavailableException;
import org.example.presentation.dto.ApiErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleNotFound(EntityNotFoundException exception) {
        return new ApiErrorResponse(Instant.now(), 404, "Not Found", exception.getMessage());
    }

    @ExceptionHandler({DomainValidationException.class, IllegalArgumentException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleBadRequest(Exception exception) {
        return new ApiErrorResponse(Instant.now(), 400, "Bad Request", exception.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiErrorResponse handleMissingResource(NoResourceFoundException exception) {
        return new ApiErrorResponse(Instant.now(), 404, "Not Found", exception.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ApiErrorResponse handleAccessDenied(AccessDeniedException exception) {
        return new ApiErrorResponse(Instant.now(), 403, "Forbidden", exception.getMessage());
    }

    @ExceptionHandler(UpstreamServiceUnavailableException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ApiErrorResponse handleServiceUnavailable(UpstreamServiceUnavailableException exception) {
        return new ApiErrorResponse(Instant.now(), 503, "Service Unavailable", exception.getMessage());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiErrorResponse handleUnexpected(Exception exception) {
        return new ApiErrorResponse(Instant.now(), 500, "Internal Server Error", exception.getMessage());
    }
}
