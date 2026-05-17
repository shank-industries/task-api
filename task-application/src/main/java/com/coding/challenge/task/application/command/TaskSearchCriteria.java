package com.coding.challenge.task.application.command;

import com.coding.challenge.task.domain.exception.InvalidTaskException;
import com.coding.challenge.task.domain.model.TaskStatus;

public record TaskSearchCriteria(
        TaskStatus status,
        Integer page,
        Integer size
) {

    private static final String PAGE_MESSAGE = "page must be greater than or equal to 0";
    private static final String SIZE_MESSAGE = "size must be greater than 0";

    public TaskSearchCriteria {
        if (page != null && page < 0) {
            throw new InvalidTaskException(PAGE_MESSAGE);
        }
        if (size != null && size <= 0) {
            throw new InvalidTaskException(SIZE_MESSAGE);
        }
        if ((page == null) != (size == null)) {
            throw new InvalidTaskException("page and size must be provided together");
        }
    }

    public boolean paged() {
        return page != null;
    }
}
