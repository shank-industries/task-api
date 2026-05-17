package com.coding.challenge.task.web.error;

public record ApiFieldError(
        String field,
        String message
) {
}
