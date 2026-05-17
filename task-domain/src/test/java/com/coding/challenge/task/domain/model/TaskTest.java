package com.coding.challenge.task.domain.model;

import com.coding.challenge.task.domain.exception.InvalidTaskException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TaskTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-05-17T00:00:00Z"), ZoneOffset.UTC);
    private static final LocalDate TOMORROW = LocalDate.of(2026, 5, 18);

    @Test
    void createsTaskWithDefaultPendingStatus() {
        Task task = Task.create("  Write tests  ", "  Cover service layer  ", null, TOMORROW, FIXED_CLOCK);

        assertThat(task.id().value()).isNotBlank();
        assertThat(task.title()).isEqualTo("Write tests");
        assertThat(task.description()).isEqualTo("Cover service layer");
        assertThat(task.status()).isEqualTo(TaskStatus.PENDING);
        assertThat(task.dueDate()).isEqualTo(TOMORROW);
    }

    @Test
    void rejectsBlankTitle() {
        assertThatThrownBy(() -> Task.create(" ", null, TaskStatus.PENDING, TOMORROW, FIXED_CLOCK))
                .isInstanceOf(InvalidTaskException.class)
                .hasMessage("title is required");
    }

    @Test
    void rejectsDueDateThatIsNotInFuture() {
        LocalDate today = LocalDate.of(2026, 5, 17);

        assertThatThrownBy(() -> Task.create("Ship API", null, TaskStatus.PENDING, today, FIXED_CLOCK))
                .isInstanceOf(InvalidTaskException.class)
                .hasMessage("due_date must be in the future");
    }

    @Test
    void updatesOnlyProvidedFields() {
        Task task = new Task(TaskId.from("task-1"), "Initial title", "Initial description", TaskStatus.PENDING, TOMORROW);

        Task updated = task.update(null, "", TaskStatus.DONE, null, FIXED_CLOCK);

        assertThat(updated.id()).isEqualTo(task.id());
        assertThat(updated.title()).isEqualTo("Initial title");
        assertThat(updated.description()).isNull();
        assertThat(updated.status()).isEqualTo(TaskStatus.DONE);
        assertThat(updated.dueDate()).isEqualTo(TOMORROW);
    }
}
