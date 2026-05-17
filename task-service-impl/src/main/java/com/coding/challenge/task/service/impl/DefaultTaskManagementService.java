package com.coding.challenge.task.service.impl;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.repository.TaskRepository;
import com.coding.challenge.task.service.TaskManagementService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DefaultTaskManagementService implements TaskManagementService {

    private static final Sort DUE_DATE_SORT = Sort.by("dueDate").ascending().and(Sort.by("id"));

    private final @NonNull TaskRepository taskRepository;

    @Override
    public Task createTask(String title, String description, TaskStatus status, LocalDate dueDate) {
        Task task = new Task(
                UUID.randomUUID().toString(),
                title,
                description,
                status == null ? TaskStatus.PENDING : status,
                dueDate
        );
        return taskRepository.save(task);
    }

    @Override
    public Task getTask(String id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Override
    public Task updateTask(String id, String title, String description, TaskStatus status, LocalDate dueDate) {
        Task task = getTask(id);
        if (title != null) {
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (status != null) {
            task.setStatus(status);
        }
        if (dueDate != null) {
            task.setDueDate(dueDate);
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
