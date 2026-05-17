package com.coding.challenge.task.infrastructure.persistence;

import com.coding.challenge.task.application.port.TaskRepository;
import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public final class InMemoryTaskRepository implements TaskRepository {

    private final ConcurrentMap<String, Task> tasks = new ConcurrentHashMap<>();

    @Override
    public Mono<Task> save(Task task) {
        return Mono.fromSupplier(() -> {
            tasks.put(task.id().value(), task);
            return task;
        });
    }

    @Override
    public Mono<Task> findById(TaskId taskId) {
        return Mono.defer(() -> Mono.justOrEmpty(tasks.get(taskId.value())));
    }

    @Override
    public Flux<Task> findAll() {
        return Flux.defer(() -> Flux.fromIterable(tasks.values()));
    }

    @Override
    public Mono<Boolean> deleteById(TaskId taskId) {
        return Mono.fromSupplier(() -> tasks.remove(taskId.value()) != null);
    }
}
