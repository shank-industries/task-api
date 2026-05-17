package com.coding.challenge.task.api;

import com.coding.challenge.task.api.config.TaskApiProperties;
import com.coding.challenge.task.api.error.GlobalExceptionHandler;
import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.service.TaskManagementService;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.UpdateTaskRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TaskControllerTest {

    private StubTaskManagementService taskManagementService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        taskManagementService = new StubTaskManagementService();

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        TaskController controller = new TaskController(taskManagementService, new TaskApiProperties(0, 20, 100));
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
    }

    @Test
    void createsTask() throws Exception {
        taskManagementService.createReturn = task("task-1", "Build API", TaskStatus.PENDING, LocalDate.of(2026, 6, 1));

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Build API\",\"description\":\"d\",\"due_date\":\"2026-06-01\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tasks/task-1"))
                .andExpect(jsonPath("$.id").value("task-1"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.due_date").value("2026-06-01"));

        assertThat(taskManagementService.lastCreateRequest.title()).isEqualTo("Build API");
    }

    @Test
    void rejectsMissingFields() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"))
                .andExpect(jsonPath("$.errors[0].field").exists());
    }

    @Test
    void rejectsPastDueDate() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\",\"due_date\":\"2000-01-01\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field=='due_date')]").exists());
    }

    @Test
    void getReturnsTask() throws Exception {
        taskManagementService.getReturn = task("task-1", "Build", TaskStatus.IN_PROGRESS, LocalDate.of(2026, 6, 1));

        mockMvc.perform(get("/tasks/task-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("task-1"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void getMaps404() throws Exception {
        taskManagementService.getThrow = new TaskNotFoundException("missing");

        mockMvc.perform(get("/tasks/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Task with id 'missing' was not found"));
    }

    @Test
    void putMaps404() throws Exception {
        taskManagementService.updateThrow = new TaskNotFoundException("missing");

        mockMvc.perform(put("/tasks/missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMaps404() throws Exception {
        taskManagementService.deleteThrow = new TaskNotFoundException("missing");

        mockMvc.perform(delete("/tasks/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/tasks/task-1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void listsWithStatusAndPagination() throws Exception {
        taskManagementService.listReturn = List.of(task("task-1", "x", TaskStatus.PENDING, LocalDate.of(2026, 6, 1)));

        mockMvc.perform(get("/tasks").param("status", "PENDING").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("task-1"));

        assertThat(taskManagementService.lastListStatus).isEqualTo(TaskStatus.PENDING);
        assertThat(taskManagementService.lastListPage).isZero();
        assertThat(taskManagementService.lastListSize).isEqualTo(10);
    }

    @Test
    void rejectsOversizedPage() throws Exception {
        mockMvc.perform(get("/tasks").param("page", "0").param("size", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("size must be less than or equal to 100"));
    }

    private static Task task(String id, String title, TaskStatus status, LocalDate dueDate) {
        return new Task(id, title, "desc", status, dueDate);
    }

    private static final class StubTaskManagementService implements TaskManagementService {

        Task createReturn;
        Task getReturn;
        Task updateReturn;
        List<Task> listReturn = List.of();
        RuntimeException getThrow;
        RuntimeException updateThrow;
        RuntimeException deleteThrow;
        CreateTaskRequest lastCreateRequest;
        UpdateTaskRequest lastUpdateRequest;
        TaskStatus lastListStatus;
        Integer lastListPage;
        Integer lastListSize;

        @Override
        public Task createTask(CreateTaskRequest request) {
            lastCreateRequest = request;
            return createReturn;
        }

        @Override
        public Task getTask(String id) {
            if (getThrow != null) throw getThrow;
            return getReturn;
        }

        @Override
        public Task updateTask(String id, UpdateTaskRequest request) {
            lastUpdateRequest = request;
            if (updateThrow != null) throw updateThrow;
            return updateReturn;
        }

        @Override
        public void deleteTask(String id) {
            if (deleteThrow != null) throw deleteThrow;
        }

        @Override
        public List<Task> listTasks(TaskStatus status, Integer page, Integer size) {
            lastListStatus = status;
            lastListPage = page;
            lastListSize = size;
            return listReturn;
        }
    }
}
