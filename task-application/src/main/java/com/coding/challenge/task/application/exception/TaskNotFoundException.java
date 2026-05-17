package com.coding.challenge.task.application.exception;

public final class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String taskId) {
        super("Task with id '%s' was not found".formatted(taskId));
    }
}
