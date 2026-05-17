package com.coding.challenge.task.domain.model;

import com.coding.challenge.task.domain.exception.InvalidTaskException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

public record Task(
        TaskId id,
        String title,
        String description,
        TaskStatus status,
        LocalDate dueDate
) {

    private static final String TITLE_REQUIRED_MESSAGE = "title is required";
    private static final String DUE_DATE_REQUIRED_MESSAGE = "due_date is required";
    private static final String DUE_DATE_FUTURE_MESSAGE = "due_date must be in the future";
    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 2_000;

    public Task {
        id = Objects.requireNonNull(id, "id is required");
        title = validateTitle(title);
        description = normalizeDescription(description);
        status = status == null ? TaskStatus.PENDING : status;
        dueDate = Objects.requireNonNull(dueDate, DUE_DATE_REQUIRED_MESSAGE);
    }

    public static Task create(
            String title,
            String description,
            TaskStatus status,
            LocalDate dueDate,
            Clock clock
    ) {
        validateDueDate(dueDate, clock);
        return new Task(TaskId.newId(), title, description, status, dueDate);
    }

    public Task update(
            String updatedTitle,
            String updatedDescription,
            TaskStatus updatedStatus,
            LocalDate updatedDueDate,
            Clock clock
    ) {
        LocalDate resolvedDueDate = updatedDueDate == null ? dueDate : updatedDueDate;
        validateDueDate(resolvedDueDate, clock);

        return new Task(
                id,
                updatedTitle == null ? title : updatedTitle,
                updatedDescription == null ? description : updatedDescription,
                updatedStatus == null ? status : updatedStatus,
                resolvedDueDate
        );
    }

    private static String validateTitle(String candidateTitle) {
        if (candidateTitle == null || candidateTitle.isBlank()) {
            throw new InvalidTaskException(TITLE_REQUIRED_MESSAGE);
        }

        String trimmedTitle = candidateTitle.trim();
        if (trimmedTitle.length() > MAX_TITLE_LENGTH) {
            throw new InvalidTaskException("title must be at most %d characters".formatted(MAX_TITLE_LENGTH));
        }
        return trimmedTitle;
    }

    private static String normalizeDescription(String candidateDescription) {
        if (candidateDescription == null || candidateDescription.isBlank()) {
            return null;
        }

        String trimmedDescription = candidateDescription.trim();
        if (trimmedDescription.length() > MAX_DESCRIPTION_LENGTH) {
            throw new InvalidTaskException("description must be at most %d characters".formatted(MAX_DESCRIPTION_LENGTH));
        }
        return trimmedDescription;
    }

    private static void validateDueDate(LocalDate candidateDueDate, Clock clock) {
        if (candidateDueDate == null) {
            throw new InvalidTaskException(DUE_DATE_REQUIRED_MESSAGE);
        }
        if (!candidateDueDate.isAfter(LocalDate.now(clock))) {
            throw new InvalidTaskException(DUE_DATE_FUTURE_MESSAGE);
        }
    }
}
