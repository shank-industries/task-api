package com.coding.challenge.task.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.repository.TaskRepository;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.UpdateTaskRequest;

@ExtendWith(MockitoExtension.class)
class DefaultTaskManagementServiceTest {

  @Mock
  private TaskRepository taskRepository;

  @InjectMocks
  private DefaultTaskManagementService taskManagementService;

  @Test
  void createsTaskWithGeneratedIdAndDefaultStatus() {
    LocalDate dueDate = LocalDate.of(2026, 5, 20);
    when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

    Task created = taskManagementService
        .createTask(new CreateTaskRequest("Build API", "Some description", null, dueDate));

    assertThat(created.getId()).isNotBlank();
    assertThat(created.getStatus()).isEqualTo(TaskStatus.PENDING);
    assertThat(created.getTitle()).isEqualTo("Build API");

    ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
    verify(taskRepository).save(captor.capture());
    assertThat(captor.getValue().getTitle()).isEqualTo("Build API");
  }

  @Test
  void getTaskThrowsWhenMissing() {
    when(taskRepository.findById("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskManagementService.getTask("missing"))
        .isInstanceOf(TaskNotFoundException.class)
        .hasMessage("Task with id 'missing' was not found");
  }

  @Test
  void updateOnlyAppliesNonNullFields() {
    Task existing =
        new Task("task-1", "Old", "Old desc", TaskStatus.PENDING, LocalDate.of(2026, 5, 20));
    when(taskRepository.findById("task-1")).thenReturn(Optional.of(existing));
    when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

    Task updated = taskManagementService.updateTask("task-1",
        new UpdateTaskRequest("New", null, TaskStatus.DONE, null));

    assertThat(updated.getTitle()).isEqualTo("New");
    assertThat(updated.getDescription()).isEqualTo("Old desc");
    assertThat(updated.getStatus()).isEqualTo(TaskStatus.DONE);
    assertThat(updated.getDueDate()).isEqualTo(LocalDate.of(2026, 5, 20));
  }

  @Test
  void updateThrowsWhenMissing() {
    when(taskRepository.findById("missing")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> taskManagementService.updateTask("missing",
        new UpdateTaskRequest("x", null, null, null))).isInstanceOf(TaskNotFoundException.class);
  }

  @Test
  void deleteThrowsWhenMissing() {
    when(taskRepository.existsById("missing")).thenReturn(false);

    assertThatThrownBy(() -> taskManagementService.deleteTask("missing"))
        .isInstanceOf(TaskNotFoundException.class);
    verify(taskRepository, never()).deleteById(any());
  }

  @Test
  void deleteRemovesTask() {
    when(taskRepository.existsById("task-1")).thenReturn(true);

    taskManagementService.deleteTask("task-1");

    verify(taskRepository).deleteById("task-1");
  }

  @Test
  void listsAllSortedByDueDate() {
    Task a = task("a", LocalDate.of(2026, 5, 20));
    Task b = task("b", LocalDate.of(2026, 5, 18));
    when(taskRepository.findAll(any(Sort.class))).thenReturn(List.of(b, a));

    List<Task> all = taskManagementService.listTasks(null, null, null);

    assertThat(all).extracting(Task::getId).containsExactly("b", "a");
  }

  @Test
  void listsByStatusAndPagination() {
    Task a = task("a", LocalDate.of(2026, 5, 20));
    when(taskRepository.findByStatus(eq(TaskStatus.PENDING), any(Pageable.class)))
        .thenReturn(List.of(a));

    List<Task> page = taskManagementService.listTasks(TaskStatus.PENDING, 1, 1);

    assertThat(page).extracting(Task::getId).containsExactly("a");
  }

  private static Task task(String id, LocalDate dueDate) {
    return new Task(id, "title-" + id, null, TaskStatus.PENDING, dueDate);
  }
}
