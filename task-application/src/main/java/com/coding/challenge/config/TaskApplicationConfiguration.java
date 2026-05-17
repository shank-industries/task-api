package com.coding.challenge.config;

import com.coding.challenge.task.domain.repository.TaskRepository;
import com.coding.challenge.task.application.service.DefaultTaskManagementService;
import com.coding.challenge.task.application.service.TaskManagementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class TaskApplicationConfiguration {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public TaskManagementService taskManagementService(TaskRepository taskRepository, Clock clock) {
        return new DefaultTaskManagementService(taskRepository, clock);
    }
}
