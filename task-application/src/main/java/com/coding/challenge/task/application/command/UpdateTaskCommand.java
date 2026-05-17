package com.coding.challenge.task.application.command;

import java.time.LocalDate;

import com.coding.challenge.task.domain.model.TaskStatus;

public record UpdateTaskCommand(
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate
) {
}
