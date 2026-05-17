package com.coding.challenge.task.web.model;

import java.time.LocalDate;

import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record TaskResponse(
        String id,
        String title,
        String description,
        TaskStatus status,
        @JsonProperty("due_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dueDate
) {

    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.id().value(),
                task.title(),
                task.description(),
                task.status(),
                task.dueDate()
        );
    }
}
