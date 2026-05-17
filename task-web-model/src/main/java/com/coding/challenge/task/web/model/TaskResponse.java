package com.coding.challenge.task.web.model;

import java.time.LocalDate;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskStatus;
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
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getDueDate()
        );
    }
}
