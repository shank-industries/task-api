package com.coding.challenge.task.service;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskStatus;

import java.time.LocalDate;
import java.util.List;

public interface TaskManagementService {

    Task createTask(String title, String description, TaskStatus status, LocalDate dueDate);

    Task getTask(String id);

    Task updateTask(String id, String title, String description, TaskStatus status, LocalDate dueDate);

    void deleteTask(String id);

    List<Task> listTasks(TaskStatus status, Integer page, Integer size);
}
