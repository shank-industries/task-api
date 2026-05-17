package com.coding.challenge.task.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskStatus;

@Repository
public interface TaskRepository extends JpaRepository<Task, String> {

  List<Task> findByStatus(TaskStatus status, Sort sort);

  List<Task> findByStatus(TaskStatus status, Pageable pageable);
}
