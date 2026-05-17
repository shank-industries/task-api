package com.coding.challenge.task.service.impl;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.repository.TaskRepository;
import com.coding.challenge.task.service.TaskManagementService;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.UpdateTaskRequest;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultTaskManagementService implements TaskManagementService {

    private static final Sort DUE_DATE_SORT = Sort.by("dueDate").ascending().and(Sort.by("id"));

    private final @NonNull TaskRepository taskRepository;

    @Override
    public Task createTask(CreateTaskRequest request) {
        Task task = Task.builder()
                .id(UUID.randomUUID().toString())
                .title(request.title())
                .description(request.description())
                .status(request.status() == null ? TaskStatus.PENDING : request.status())
                .dueDate(request.dueDate())
                .build();
        return taskRepository.save(task);
    }

    @Override
    public Task getTask(String id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    public Task updateTask(String id, UpdateTaskRequest request) {
        Task task = getTask(id);
        if (request.title() != null) {
            task.setTitle(request.title());
        }
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
        return taskRepository.save(task);
    }

    @Override
    public void deleteTask(String id) {
        if (!taskRepository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        taskRepository.deleteById(id);
    }

    @Override
    public List<Task> listTasks(TaskStatus status, Integer page, Integer size) {
        if (page != null && size != null) {
            Pageable pageable = PageRequest.of(page, size, DUE_DATE_SORT);
            return status == null
                    ? taskRepository.findAll(pageable).getContent()
                    : taskRepository.findByStatus(status, pageable);
        }
        return status == null
                ? taskRepository.findAll(DUE_DATE_SORT)
                : taskRepository.findByStatus(status, DUE_DATE_SORT);
    }
}
