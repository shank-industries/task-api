package com.coding.challenge.task.application.service;

import com.coding.challenge.task.application.command.CreateTaskCommand;
import com.coding.challenge.task.application.command.TaskSearchCriteria;
import com.coding.challenge.task.application.command.UpdateTaskCommand;
import com.coding.challenge.task.application.exception.TaskNotFoundException;
import com.coding.challenge.task.application.port.TaskRepository;
import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.util.Comparator;
import java.util.Objects;

public final class DefaultTaskManagementService implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final Clock clock;

    public DefaultTaskManagementService(TaskRepository taskRepository, Clock clock) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository is required");
        this.clock = Objects.requireNonNull(clock, "clock is required");
    }

    @Override
    public Mono<Task> createTask(CreateTaskCommand command) {
        return Mono.defer(() -> {
            Task task = Task.create(
                    command.title(),
                    command.description(),
                    command.status(),
                    command.dueDate(),
                    clock
            );
            return taskRepository.save(task);
        });
    }

    @Override
    public Mono<Task> getTask(String taskId) {
        return Mono.defer(() -> {
            TaskId id = TaskId.from(taskId);
            return taskRepository.findById(id)
                    .switchIfEmpty(Mono.error(new TaskNotFoundException(id.value())));
        });
    }

    @Override
    public Mono<Task> updateTask(String taskId, UpdateTaskCommand command) {
        return Mono.defer(() -> {
            TaskId id = TaskId.from(taskId);
            return taskRepository.findById(id)
                    .switchIfEmpty(Mono.error(new TaskNotFoundException(id.value())))
                    .map(existingTask -> existingTask.update(
                            command.title(),
                            command.description(),
                            command.status(),
                            command.dueDate(),
                            clock
                    ))
                    .flatMap(taskRepository::save);
        });
    }

    @Override
    public Mono<Void> deleteTask(String taskId) {
        return Mono.defer(() -> {
            TaskId id = TaskId.from(taskId);
            return taskRepository.deleteById(id)
                    .flatMap(deleted -> deleted
                            ? Mono.<Void>empty()
                            : Mono.error(new TaskNotFoundException(id.value())));
        });
    }

    @Override
    public Flux<Task> listTasks(TaskSearchCriteria criteria) {
        return Flux.defer(() -> {
            Flux<Task> tasks = taskRepository.findAll()
                    .filter(task -> criteria.status() == null || task.status() == criteria.status())
                    .sort(Comparator.comparing(Task::dueDate).thenComparing(task -> task.id().value()));

            if (!criteria.paged()) {
                return tasks;
            }

            long offset = (long) criteria.page() * criteria.size();
            return tasks.skip(offset).take(criteria.size());
        });
    }
}
