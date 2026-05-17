package com.coding.challenge.task.infrastructure.persistence;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.coding.challenge.task.domain.model.Task;
import com.coding.challenge.task.domain.model.TaskId;
import com.coding.challenge.task.domain.model.TaskStatus;

import reactor.test.StepVerifier;

class InMemoryTaskRepositoryTest {

  private final InMemoryTaskRepository taskRepository = new InMemoryTaskRepository();

  @Test
  void savesAndFindsTaskById() {
    Task task = task("task-1");

    StepVerifier.create(taskRepository.save(task)).expectNext(task).verifyComplete();

    StepVerifier.create(taskRepository.findById(TaskId.from("task-1"))).expectNext(task)
        .verifyComplete();
  }

  @Test
  void returnsEmptyWhenTaskDoesNotExist() {
    StepVerifier.create(taskRepository.findById(TaskId.from("missing"))).verifyComplete();
  }

  @Test
  void deletesTask() {
    Task task = task("task-1");

    StepVerifier.create(taskRepository.save(task).then(taskRepository.deleteById(task.id())))
        .expectNext(true).verifyComplete();

    StepVerifier.create(taskRepository.findById(task.id())).verifyComplete();
  }

  @Test
  void returnsFalseWhenDeletingMissingTask() {
    StepVerifier.create(taskRepository.deleteById(TaskId.from("missing"))).expectNext(false)
        .verifyComplete();
  }

  private Task task(String id) {
    return new Task(TaskId.from(id), "Task " + id, null, TaskStatus.PENDING,
        LocalDate.of(2026, 5, 20));
  }
}
