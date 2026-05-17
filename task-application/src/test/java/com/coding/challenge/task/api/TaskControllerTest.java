package com.coding.challenge.task.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import com.coding.challenge.task.api.config.TaskApiProperties;
import com.coding.challenge.task.api.error.GlobalExceptionHandler;
import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.service.TaskManagementService;
import com.coding.challenge.task.web.model.CreateTaskRequest;
import com.coding.challenge.task.web.model.UpdateTaskRequest;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

  @Mock
  private TaskManagementService taskManagementService;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
    validator.afterPropertiesSet();

    TaskController controller =
        new TaskController(taskManagementService, new TaskApiProperties(0, 20, 100));
    mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(new GlobalExceptionHandler()).setValidator(validator).build();
  }

  @Test
  void createsTask() throws Exception {
    Task task = task("task-1", "Build API", TaskStatus.PENDING, LocalDate.of(2026, 6, 1));
    when(taskManagementService.createTask(any(CreateTaskRequest.class))).thenReturn(task);

    mockMvc
        .perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"Build API\",\"description\":\"d\",\"due_date\":\"2026-06-01\"}"))
        .andExpect(status().isCreated()).andExpect(header().string("Location", "/tasks/task-1"))
        .andExpect(jsonPath("$.id").value("task-1"))
        .andExpect(jsonPath("$.status").value("PENDING"))
        .andExpect(jsonPath("$.due_date").value("2026-06-01"));

    ArgumentCaptor<CreateTaskRequest> captor = ArgumentCaptor.forClass(CreateTaskRequest.class);
    verify(taskManagementService).createTask(captor.capture());
    assertThat(captor.getValue().title()).isEqualTo("Build API");
  }

  @Test
  void rejectsMissingFields() throws Exception {
    mockMvc
        .perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
            .content("{\"description\":\"x\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Request validation failed"))
        .andExpect(jsonPath("$.errors[0].field").exists());
  }

  @Test
  void rejectsPastDueDate() throws Exception {
    mockMvc
        .perform(post("/tasks").contentType(MediaType.APPLICATION_JSON)
            .content("{\"title\":\"x\",\"due_date\":\"2000-01-01\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[?(@.field=='due_date')]").exists());
  }

  @Test
  void getReturnsTask() throws Exception {
    when(taskManagementService.getTask("task-1"))
        .thenReturn(task("task-1", "Build", TaskStatus.IN_PROGRESS, LocalDate.of(2026, 6, 1)));

    mockMvc.perform(get("/tasks/task-1")).andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("task-1"))
        .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
  }

  @Test
  void getMaps404() throws Exception {
    when(taskManagementService.getTask("missing")).thenThrow(new TaskNotFoundException("missing"));

    mockMvc.perform(get("/tasks/missing")).andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Task with id 'missing' was not found"));
  }

  @Test
  void putMaps404() throws Exception {
    when(taskManagementService.updateTask(eq("missing"), any(UpdateTaskRequest.class)))
        .thenThrow(new TaskNotFoundException("missing"));

    mockMvc.perform(
        put("/tasks/missing").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\"}"))
        .andExpect(status().isNotFound());
  }

  @Test
  void deleteMaps404() throws Exception {
    doThrow(new TaskNotFoundException("missing")).when(taskManagementService).deleteTask("missing");

    mockMvc.perform(delete("/tasks/missing")).andExpect(status().isNotFound());
  }

  @Test
  void deleteReturns204() throws Exception {
    mockMvc.perform(delete("/tasks/task-1")).andExpect(status().isNoContent());
    verify(taskManagementService).deleteTask("task-1");
  }

  @Test
  void listsWithStatusAndPagination() throws Exception {
    when(taskManagementService.listTasks(eq(TaskStatus.PENDING), eq(0), eq(10)))
        .thenReturn(List.of(task("task-1", "x", TaskStatus.PENDING, LocalDate.of(2026, 6, 1))));

    mockMvc.perform(get("/tasks").param("status", "PENDING").param("page", "0").param("size", "10"))
        .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value("task-1"));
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
}
