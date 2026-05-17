package com.coding.challenge.task.web.api;

import com.coding.challenge.task.application.command.TaskSearchCriteria;
import com.coding.challenge.task.application.service.TaskManagementService;
import com.coding.challenge.task.domain.model.TaskStatus;
import com.coding.challenge.task.web.config.TaskApiProperties;
import com.coding.challenge.task.web.error.InvalidRequestException;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.TaskRequestMapper;
import com.coding.challenge.task.web.model.TaskResponse;
import com.coding.challenge.task.web.model.UpdateTaskRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Objects;

@RestController
@RequestMapping(TaskController.TASKS_PATH)
public final class TaskController {

    public static final String TASKS_PATH = "/tasks";
    private static final String ID_PATH = "/{id}";
    private static final String PAGE_ERROR_MESSAGE = "page must be greater than or equal to 0";
    private static final String SIZE_ERROR_MESSAGE = "size must be greater than 0";

    private final TaskManagementService taskManagementService;
    private final TaskApiProperties taskApiProperties;

    public TaskController(TaskManagementService taskManagementService, TaskApiProperties taskApiProperties) {
        this.taskManagementService = Objects.requireNonNull(taskManagementService, "taskManagementService is required");
        this.taskApiProperties = Objects.requireNonNull(taskApiProperties, "taskApiProperties is required");
    }

    @PostMapping
    public Mono<ResponseEntity<TaskResponse>> createTask(@Valid @RequestBody CreateTaskRequest request) {
        return taskManagementService.createTask(TaskRequestMapper.toCommand(request))
                .map(TaskResponse::from)
                .map(response -> ResponseEntity
                        .created(URI.create(TASKS_PATH + "/" + response.id()))
                        .body(response));
    }

    @GetMapping(ID_PATH)
    public Mono<TaskResponse> getTask(@PathVariable String id) {
        return taskManagementService.getTask(id)
                .map(TaskResponse::from);
    }

    @PutMapping(ID_PATH)
    public Mono<TaskResponse> updateTask(
            @PathVariable String id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        return taskManagementService.updateTask(id, TaskRequestMapper.toCommand(request))
                .map(TaskResponse::from);
    }

    @DeleteMapping(ID_PATH)
    public Mono<ResponseEntity<Void>> deleteTask(@PathVariable String id) {
        return taskManagementService.deleteTask(id)
                .thenReturn(ResponseEntity.noContent().build());
    }

    @GetMapping
    public Flux<TaskResponse> listTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        TaskSearchCriteria criteria = toSearchCriteria(status, page, size);
        return taskManagementService.listTasks(criteria)
                .map(TaskResponse::from);
    }

    private TaskSearchCriteria toSearchCriteria(TaskStatus status, Integer page, Integer size) {
        if (page == null && size == null) {
            return new TaskSearchCriteria(status, null, null);
        }

        int resolvedPage = page == null ? taskApiProperties.defaultPage() : page;
        int resolvedSize = size == null ? taskApiProperties.defaultSize() : size;

        if (resolvedPage < 0) {
            throw new InvalidRequestException(PAGE_ERROR_MESSAGE);
        }
        if (resolvedSize <= 0) {
            throw new InvalidRequestException(SIZE_ERROR_MESSAGE);
        }
        if (resolvedSize > taskApiProperties.maxSize()) {
            throw new InvalidRequestException("size must be less than or equal to " + taskApiProperties.maxSize());
        }

        return new TaskSearchCriteria(status, resolvedPage, resolvedSize);
    }
}
