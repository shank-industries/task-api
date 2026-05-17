package com.coding.challenge.task.application.command;

import com.coding.challenge.task.domain.model.TaskStatus;

import java.time.LocalDate;

public record CreateTaskCommand(
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate
) {
}
