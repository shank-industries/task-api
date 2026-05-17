package com.coding.challenge.task.application.service;

import com.coding.challenge.task.application.command.CreateTaskCommand;
import com.coding.challenge.task.application.command.TaskSearchCriteria;
import com.coding.challenge.task.application.command.UpdateTaskCommand;
import com.coding.challenge.task.domain.model.Task;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TaskManagementService {

    Mono<Task> createTask(CreateTaskCommand command);

    Mono<Task> getTask(String taskId);

    Mono<Task> updateTask(String taskId, UpdateTaskCommand command);

    Mono<Void> deleteTask(String taskId);

    Flux<Task> listTasks(TaskSearchCriteria criteria);
}
