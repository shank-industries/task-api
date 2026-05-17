package com.coding.challenge.task.web.error;

import com.coding.challenge.task.application.exception.TaskNotFoundException;
import com.coding.challenge.task.domain.exception.InvalidTaskException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;

import java.util.Comparator;
import java.util.List;

@RestControllerAdvice
public final class TaskExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskExceptionHandler.class);
    private static final String VALIDATION_FAILED_MESSAGE = "Request validation failed";
    private static final String MALFORMED_REQUEST_MESSAGE = "Request body or parameters are invalid";
    private static final String INTERNAL_ERROR_MESSAGE = "An unexpected error occurred";

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTaskNotFound(
            TaskNotFoundException exception,
            ServerWebExchange exchange
    ) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage(), exchange);
    }

    @ExceptionHandler({InvalidTaskException.class, InvalidRequestException.class})
    public ResponseEntity<ErrorResponse> handleInvalidTask(RuntimeException exception, ServerWebExchange exchange) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage(), exchange);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            WebExchangeBindException exception,
            ServerWebExchange exchange
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        List<ApiFieldError> fieldErrors = exception.getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(fieldError -> new ApiFieldError(toSnakeCase(fieldError.getField()), fieldError.getDefaultMessage()))
                .toList();

        ErrorResponse response = ErrorResponse.withFieldErrors(
                status.value(),
                status.getReasonPhrase(),
                VALIDATION_FAILED_MESSAGE,
                path(exchange),
                fieldErrors
        );
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            ServerWebExchange exchange
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        List<ApiFieldError> fieldErrors = exception.getConstraintViolations().stream()
                .map(violation -> new ApiFieldError(
                        toSnakeCase(violation.getPropertyPath().toString()),
                        violation.getMessage()
                ))
                .toList();
        ErrorResponse response = ErrorResponse.withFieldErrors(
                status.value(),
                status.getReasonPhrase(),
                VALIDATION_FAILED_MESSAGE,
                path(exchange),
                fieldErrors
        );
        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler({
            ServerWebInputException.class,
            DecodingException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<ErrorResponse> handleBadInput(Exception exception, ServerWebExchange exchange) {
        return error(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST_MESSAGE, exchange);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception, ServerWebExchange exchange) {
        LOGGER.error("Unhandled task API error", exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR_MESSAGE, exchange);
    }

    private ResponseEntity<ErrorResponse> error(HttpStatus status, String message, ServerWebExchange exchange) {
        return ResponseEntity.status(status)
                .body(ErrorResponse.of(status.value(), status.getReasonPhrase(), message, path(exchange)));
    }

    private String path(ServerWebExchange exchange) {
        return exchange.getRequest().getPath().pathWithinApplication().value();
    }

    private String toSnakeCase(String fieldName) {
        return fieldName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
    }
}
