package com.coding.challenge.task.api.error;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.web.model.ApiFieldError;
import com.coding.challenge.task.web.model.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public final class GlobalExceptionHandler {

  private static final String VALIDATION_FAILED_MESSAGE = "Request validation failed";
  private static final String MALFORMED_REQUEST_MESSAGE = "Request body or parameters are invalid";
  private static final String INTERNAL_ERROR_MESSAGE = "An unexpected error occurred";

  @ExceptionHandler(TaskNotFoundException.class)
  public ResponseEntity<ErrorResponse> handleTaskNotFound(TaskNotFoundException exception,
      HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, exception.getMessage(), request);
  }

  @ExceptionHandler(InvalidRequestException.class)
  public ResponseEntity<ErrorResponse> handleInvalidRequest(InvalidRequestException exception,
      HttpServletRequest request) {
    return error(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException exception,
      HttpServletRequest request) {
    HttpStatus status = HttpStatus.BAD_REQUEST;
    List<ApiFieldError> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
        .sorted(Comparator.comparing(fe -> fe.getField()))
        .map(fe -> new ApiFieldError(toSnakeCase(fe.getField()), fe.getDefaultMessage())).toList();
    return ResponseEntity.status(status).body(ErrorResponse.withFieldErrors(status.value(),
        status.getReasonPhrase(), VALIDATION_FAILED_MESSAGE, request.getRequestURI(), fieldErrors));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(
      ConstraintViolationException exception, HttpServletRequest request) {
    HttpStatus status = HttpStatus.BAD_REQUEST;
    List<ApiFieldError> fieldErrors = exception.getConstraintViolations().stream()
        .map(v -> new ApiFieldError(toSnakeCase(v.getPropertyPath().toString()), v.getMessage()))
        .toList();
    return ResponseEntity.status(status).body(ErrorResponse.withFieldErrors(status.value(),
        status.getReasonPhrase(), VALIDATION_FAILED_MESSAGE, request.getRequestURI(), fieldErrors));
  }

  @ExceptionHandler({HttpMessageNotReadableException.class,
      MethodArgumentTypeMismatchException.class})
  public ResponseEntity<ErrorResponse> handleBadInput(Exception exception,
      HttpServletRequest request) {
    return error(HttpStatus.BAD_REQUEST, MALFORMED_REQUEST_MESSAGE, request);
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ErrorResponse> handleNoResource(NoResourceFoundException exception,
      HttpServletRequest request) {
    return error(HttpStatus.NOT_FOUND, "Resource not found: " + exception.getResourcePath(),
        request);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception,
      HttpServletRequest request) {
    log.error("Unhandled task API error", exception);
    return error(HttpStatus.INTERNAL_SERVER_ERROR, INTERNAL_ERROR_MESSAGE, request);
  }

  private ResponseEntity<ErrorResponse> error(HttpStatus status, String message,
      HttpServletRequest request) {
    return ResponseEntity.status(status).body(ErrorResponse.of(status.value(),
        status.getReasonPhrase(), message, request.getRequestURI()));
  }

  private String toSnakeCase(String fieldName) {
    return fieldName.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase();
  }
}
