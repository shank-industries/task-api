package com.coding.challenge.task.web.model;

import com.coding.challenge.task.application.command.CreateTaskCommand;
import com.coding.challenge.task.application.command.UpdateTaskCommand;

public final class TaskRequestMapper {

    private TaskRequestMapper() {
    }

    public static CreateTaskCommand toCommand(CreateTaskRequest request) {
        return new CreateTaskCommand(
                request.title(),
                request.description(),
                request.status(),
                request.dueDate()
        );
    }

    public static UpdateTaskCommand toCommand(UpdateTaskRequest request) {
        return new UpdateTaskCommand(
                request.title(),
                request.description(),
                request.status(),
                request.dueDate()
        );
    }
}
