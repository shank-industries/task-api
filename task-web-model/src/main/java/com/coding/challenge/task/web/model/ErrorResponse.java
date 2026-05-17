package com.coding.challenge.task.web.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<ApiFieldError> errors
) {

    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path, List.of());
    }

    public static ErrorResponse withFieldErrors(
            int status,
            String error,
            String message,
            String path,
            List<ApiFieldError> errors
    ) {
        return new ErrorResponse(Instant.now(), status, error, message, path, errors);
    }
}
