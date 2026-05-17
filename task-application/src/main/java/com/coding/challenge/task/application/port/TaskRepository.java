package com.coding.challenge.task.application.port;

import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface TaskRepository {

    Mono<Task> save(Task task);

    Mono<Task> findById(TaskId taskId);

    Flux<Task> findAll();

    Mono<Boolean> deleteById(TaskId taskId);
}
