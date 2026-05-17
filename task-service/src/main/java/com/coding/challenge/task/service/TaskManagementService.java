package com.coding.challenge.task.service;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.UpdateTaskRequest;

import java.util.List;

public interface TaskManagementService {

    Task createTask(CreateTaskRequest request);

    Task getTask(String id);

    Task updateTask(String id, UpdateTaskRequest request);

    void deleteTask(String id);

    List<Task> listTasks(TaskStatus status, Integer page, Integer size);
}
