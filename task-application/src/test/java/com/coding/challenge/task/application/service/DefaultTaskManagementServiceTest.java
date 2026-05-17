package com.coding.challenge.task.application.service;

import com.coding.challenge.task.application.command.CreateTaskCommand;
import com.coding.challenge.task.application.command.TaskSearchCriteria;
import com.coding.challenge.task.application.command.UpdateTaskCommand;
import com.coding.challenge.task.application.exception.TaskNotFoundException;
import com.coding.challenge.task.application.port.TaskRepository;
import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import com.coding.challenge.task.domain.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultTaskManagementServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-05-17T00:00:00Z"), ZoneOffset.UTC);

    private RecordingTaskRepository taskRepository;
    private DefaultTaskManagementService taskManagementService;

    @BeforeEach
    void setUp() {
        taskRepository = new RecordingTaskRepository();
        taskManagementService = new DefaultTaskManagementService(taskRepository, FIXED_CLOCK);
    }

    @Test
    void createsAndSavesTask() {
        LocalDate dueDate = LocalDate.of(2026, 5, 20);

        StepVerifier.create(taskManagementService.createTask(new CreateTaskCommand(
                        "Build API",
                        "Reactive service",
                        null,
                        dueDate
                )))
                .assertNext(task -> {
                    assertThat(task.id().value()).isNotBlank();
                    assertThat(task.title()).isEqualTo("Build API");
                    assertThat(task.status()).isEqualTo(TaskStatus.PENDING);
                    assertThat(task.dueDate()).isEqualTo(dueDate);
                })
                .verifyComplete();

        assertThat(taskRepository.lastSavedTask.title()).isEqualTo("Build API");
    }

    @Test
    void returnsNotFoundWhenTaskDoesNotExist() {
        StepVerifier.create(taskManagementService.getTask("missing"))
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOf(TaskNotFoundException.class)
                        .hasMessage("Task with id 'missing' was not found"))
                .verify();
    }

    @Test
    void updatesExistingTask() {
        Task existingTask = task("task-1", "Old title", TaskStatus.PENDING, LocalDate.of(2026, 5, 20));
        taskRepository.put(existingTask);

        StepVerifier.create(taskManagementService.updateTask(
                        "task-1",
                        new UpdateTaskCommand("New title", null, TaskStatus.IN_PROGRESS, LocalDate.of(2026, 5, 21))
                ))
                .assertNext(task -> {
                    assertThat(task.id().value()).isEqualTo("task-1");
                    assertThat(task.title()).isEqualTo("New title");
                    assertThat(task.description()).isEqualTo("description-task-1");
                    assertThat(task.status()).isEqualTo(TaskStatus.IN_PROGRESS);
                    assertThat(task.dueDate()).isEqualTo(LocalDate.of(2026, 5, 21));
                })
                .verifyComplete();
    }

    @Test
    void deletesExistingTask() {
        taskRepository.put(task("task-1", "Delete me", TaskStatus.PENDING, LocalDate.of(2026, 5, 20)));

        StepVerifier.create(taskManagementService.deleteTask("task-1"))
                .verifyComplete();

        assertThat(taskRepository.deletedTaskId).isEqualTo(TaskId.from("task-1"));
    }

    @Test
    void listsTasksSortedByDueDateWithStatusFilterAndPagination() {
        Task first = task("first", "First", TaskStatus.PENDING, LocalDate.of(2026, 5, 18));
        Task second = task("second", "Second", TaskStatus.PENDING, LocalDate.of(2026, 5, 19));
        Task done = task("done", "Done", TaskStatus.DONE, LocalDate.of(2026, 5, 17));
        Task third = task("third", "Third", TaskStatus.PENDING, LocalDate.of(2026, 5, 20));
        taskRepository.put(third);
        taskRepository.put(done);
        taskRepository.put(second);
        taskRepository.put(first);

        StepVerifier.create(taskManagementService.listTasks(new TaskSearchCriteria(TaskStatus.PENDING, 1, 1)))
                .expectNext(second)
                .verifyComplete();
    }

    private Task task(String id, String title, TaskStatus status, LocalDate dueDate) {
        return new Task(TaskId.from(id), title, "description-" + id, status, dueDate);
    }

    private static final class RecordingTaskRepository implements TaskRepository {

        private final Map<String, Task> tasks = new LinkedHashMap<>();
        private Task lastSavedTask;
        private TaskId deletedTaskId;

        @Override
        public Mono<Task> save(Task task) {
            lastSavedTask = task;
            tasks.put(task.id().value(), task);
            return Mono.just(task);
        }

        @Override
        public Mono<Task> findById(TaskId taskId) {
            return Mono.justOrEmpty(tasks.get(taskId.value()));
        }

        @Override
        public Flux<Task> findAll() {
            Collection<Task> snapshot = tasks.values();
            return Flux.fromIterable(snapshot);
        }

        @Override
        public Mono<Boolean> deleteById(TaskId taskId) {
            deletedTaskId = taskId;
            return Mono.just(tasks.remove(taskId.value()) != null);
        }

        private void put(Task task) {
            tasks.put(task.id().value(), task);
        }
    }
}
