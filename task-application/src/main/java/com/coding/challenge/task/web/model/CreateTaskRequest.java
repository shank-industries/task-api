package com.coding.challenge.task.web.model;

import java.time.LocalDate;

import com.coding.challenge.task.domain.model.TaskStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @NotBlank(message = "title is required")
        @Size(max = 120, message = "title must be at most 120 characters")
        String title,

        @Size(max = 2000, message = "description must be at most 2000 characters")
        String description,

        TaskStatus status,

        @JsonProperty("due_date")
        @JsonFormat(pattern = "yyyy-MM-dd")
        @NotNull(message = "due_date is required")
        @Future(message = "due_date must be in the future")
        LocalDate dueDate
) {
}
