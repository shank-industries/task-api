package com.coding.challenge.task.model;

public final class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String taskId) {
        super("Task with id '%s' was not found".formatted(taskId));
    }
}
