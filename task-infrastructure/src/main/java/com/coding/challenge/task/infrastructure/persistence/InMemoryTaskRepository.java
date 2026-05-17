package com.coding.challenge.task.infrastructure.persistence;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Repository;

import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import com.coding.challenge.task.domain.repository.TaskRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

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
