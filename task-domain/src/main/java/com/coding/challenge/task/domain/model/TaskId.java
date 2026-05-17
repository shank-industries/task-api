package com.coding.challenge.task.domain.model;

import com.coding.challenge.task.domain.exception.InvalidTaskException;

import java.util.UUID;

public record TaskId(String value) {

    private static final String BLANK_ID_MESSAGE = "Task id must not be blank";

    public TaskId {
        if (value == null || value.isBlank()) {
            throw new InvalidTaskException(BLANK_ID_MESSAGE);
        }
    }

    public static TaskId newId() {
        return new TaskId(UUID.randomUUID().toString());
    }

    public static TaskId from(String value) {
        return new TaskId(value);
    }
}
