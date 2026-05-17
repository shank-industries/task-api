package com.coding.challenge.task.web.api;

import com.coding.challenge.task.application.command.CreateTaskCommand;
import com.coding.challenge.task.application.command.TaskSearchCriteria;
import com.coding.challenge.task.application.exception.TaskNotFoundException;
import com.coding.challenge.task.application.service.TaskManagementService;
import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import com.coding.challenge.task.domain.model.TaskStatus;
import com.coding.challenge.task.web.config.TaskApiProperties;
import com.coding.challenge.task.web.error.TaskExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class TaskControllerTest {

    private StubTaskManagementService taskManagementService;
    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        taskManagementService = new StubTaskManagementService();

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        TaskController taskController = new TaskController(
                taskManagementService,
                new TaskApiProperties(0, 20, 100)
        );
        webTestClient = WebTestClient.bindToController(taskController)
                .controllerAdvice(new TaskExceptionHandler())
                .validator(validator)
                .build();
    }

    @Test
    void createsTask() {
        Task task = task("task-1", "Build API", TaskStatus.PENDING, LocalDate.of(2026, 6, 1));
        taskManagementService.createTaskResult = Mono.just(task);

        webTestClient.post()
                .uri("/tasks")
                .bodyValue(Map.of(
                        "title", "Build API",
                        "description", "Reactive endpoint",
                        "due_date", "2026-06-01"
                ))
                .exchange()
                .expectStatus().isCreated()
                .expectHeader().valueEquals("Location", "/tasks/task-1")
                .expectBody()
                .jsonPath("$.id").isEqualTo("task-1")
                .jsonPath("$.title").isEqualTo("Build API")
                .jsonPath("$.status").isEqualTo("PENDING")
                .jsonPath("$.due_date").isEqualTo("2026-06-01");

        assertThat(taskManagementService.lastCreateTaskCommand.status()).isNull();
        assertThat(taskManagementService.lastCreateTaskCommand.dueDate()).isEqualTo(LocalDate.of(2026, 6, 1));
    }

    @Test
    void returnsBadRequestForMissingRequiredFields() {
        webTestClient.post()
                .uri("/tasks")
                .bodyValue(Map.of("description", "No title or date"))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Request validation failed")
                .jsonPath("$.errors[0].field").exists();
    }

    @Test
    void returnsTaskById() {
        taskManagementService.getTaskResult = Mono.just(task(
                "task-1",
                "Build API",
                TaskStatus.IN_PROGRESS,
                LocalDate.of(2026, 6, 1)
        ));

        webTestClient.get()
                .uri("/tasks/task-1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo("task-1")
                .jsonPath("$.status").isEqualTo("IN_PROGRESS");
    }

    @Test
    void mapsNotFoundTo404() {
        taskManagementService.getTaskResult = Mono.error(new TaskNotFoundException("missing"));

        webTestClient.get()
                .uri("/tasks/missing")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Task with id 'missing' was not found");
    }

    @Test
    void listsTasksWithStatusFilterAndPagination() {
        taskManagementService.listTasksResult = Flux.just(task(
                "task-1",
                "Build API",
                TaskStatus.PENDING,
                LocalDate.of(2026, 6, 1)
        ));

        webTestClient.get()
                .uri("/tasks?status=PENDING&page=0&size=10")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo("task-1");

        assertThat(taskManagementService.lastTaskSearchCriteria.status()).isEqualTo(TaskStatus.PENDING);
        assertThat(taskManagementService.lastTaskSearchCriteria.page()).isZero();
        assertThat(taskManagementService.lastTaskSearchCriteria.size()).isEqualTo(10);
    }

    @Test
    void rejectsOversizedPageSize() {
        webTestClient.get()
                .uri("/tasks?page=0&size=101")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("size must be less than or equal to 100");
    }

    private Task task(String id, String title, TaskStatus status, LocalDate dueDate) {
        return new Task(TaskId.from(id), title, "description", status, dueDate);
    }

    private static final class StubTaskManagementService implements TaskManagementService {

        private Mono<Task> createTaskResult = Mono.empty();
        private Mono<Task> getTaskResult = Mono.empty();
        private Mono<Task> updateTaskResult = Mono.empty();
        private Mono<Void> deleteTaskResult = Mono.empty();
        private Flux<Task> listTasksResult = Flux.empty();
        private CreateTaskCommand lastCreateTaskCommand;
        private TaskSearchCriteria lastTaskSearchCriteria;

        @Override
        public Mono<Task> createTask(CreateTaskCommand command) {
            lastCreateTaskCommand = command;
            return createTaskResult;
        }

        @Override
        public Mono<Task> getTask(String taskId) {
            return getTaskResult;
        }

        @Override
        public Mono<Task> updateTask(String taskId, com.coding.challenge.task.application.command.UpdateTaskCommand command) {
            return updateTaskResult;
        }

        @Override
        public Mono<Void> deleteTask(String taskId) {
            return deleteTaskResult;
        }

        @Override
        public Flux<Task> listTasks(TaskSearchCriteria criteria) {
            lastTaskSearchCriteria = criteria;
            return listTasksResult;
        }
    }
}
