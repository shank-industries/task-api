package com.coding.challenge.task.api;

import com.coding.challenge.task.api.config.TaskApiProperties;
import com.coding.challenge.task.api.error.InvalidRequestException;
import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.service.TaskManagementService;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.TaskResponse;
import com.coding.challenge.task.web.model.UpdateTaskRequest;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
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

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(TaskController.TASKS_PATH)
@RequiredArgsConstructor
public final class TaskController {

    static final String TASKS_PATH = "/tasks";

    private final @NonNull TaskManagementService taskManagementService;
    private final @NonNull TaskApiProperties taskApiProperties;

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task created = taskManagementService.createTask(
                request.title(),
                request.description(),
                request.status(),
                request.dueDate()
        );
        TaskResponse response = TaskResponse.from(created);
        return ResponseEntity.created(URI.create(TASKS_PATH + "/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public TaskResponse getTask(@PathVariable String id) {
        return TaskResponse.from(taskManagementService.getTask(id));
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@PathVariable String id, @Valid @RequestBody UpdateTaskRequest request) {
        Task updated = taskManagementService.updateTask(
                id,
                request.title(),
                request.description(),
                request.status(),
                request.dueDate()
        );
        return TaskResponse.from(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable String id) {
        taskManagementService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<TaskResponse> listTasks(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        Integer resolvedPage = page;
        Integer resolvedSize = size;
        if (page != null || size != null) {
            resolvedPage = page == null ? taskApiProperties.defaultPage() : page;
            resolvedSize = size == null ? taskApiProperties.defaultSize() : size;
            validatePaging(resolvedPage, resolvedSize);
        }
        return taskManagementService.listTasks(status, resolvedPage, resolvedSize).stream()
                .map(TaskResponse::from)
                .toList();
    }

    private void validatePaging(int page, int size) {
        if (page < 0) {
            throw new InvalidRequestException("page must be greater than or equal to 0");
        }
        if (size <= 0) {
            throw new InvalidRequestException("size must be greater than 0");
        }
        if (size > taskApiProperties.maxSize()) {
            throw new InvalidRequestException("size must be less than or equal to " + taskApiProperties.maxSize());
        }
    }
}
