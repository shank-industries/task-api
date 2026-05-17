package com.coding.challenge;

import com.coding.challenge.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void resetDb() {
        taskRepository.deleteAll();
    }

    @Test
    void supportsCreateRetrieveUpdateAndDeleteLifecycle() throws Exception {
        LocalDate dueDate = LocalDate.now().plusDays(5);

        String createdId = createTask("Initial title", "PENDING", dueDate);

        mockMvc.perform(get("/tasks/{id}", createdId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId))
                .andExpect(jsonPath("$.title").value("Initial title"));

        mockMvc.perform(put("/tasks/{id}", createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(
                                "{\"title\":\"Updated title\",\"status\":\"DONE\",\"due_date\":\"%s\"}",
                                dueDate.plusDays(1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.status").value("DONE"))
                .andExpect(jsonPath("$.due_date").value(dueDate.plusDays(1).toString()));

        mockMvc.perform(delete("/tasks/{id}", createdId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/tasks/{id}", createdId))
                .andExpect(status().isNotFound());
    }

    @Test
    void put404OnMissing() throws Exception {
        mockMvc.perform(put("/tasks/missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete404OnMissing() throws Exception {
        mockMvc.perform(delete("/tasks/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listsTasksSortedByDueDateAndFiltersByStatus() throws Exception {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        createTask("Later pending", "PENDING", tomorrow.plusDays(2));
        createTask("Done task", "DONE", tomorrow);
        createTask("Earlier pending", "PENDING", tomorrow.plusDays(1));

        mockMvc.perform(get("/tasks").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Earlier pending"))
                .andExpect(jsonPath("$[1].title").value("Later pending"));

        mockMvc.perform(get("/tasks").param("status", "PENDING").param("page", "0").param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Earlier pending"));
    }

    @Test
    void rejectsInvalidCreateRequest() throws Exception {
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format(
                                "{\"title\":\"Past task\",\"due_date\":\"%s\"}",
                                LocalDate.now().minusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request validation failed"));
    }

    private String createTask(String title, String status, LocalDate dueDate) throws Exception {
        String body = String.format(
                "{\"title\":\"%s\",\"description\":\"integration-test\",\"status\":\"%s\",\"due_date\":\"%s\"}",
                title, status, dueDate);

        ResultActions result = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        String json = result.andReturn().getResponse().getContentAsString();
        int idStart = json.indexOf("\"id\":\"") + 6;
        int idEnd = json.indexOf("\"", idStart);
        return json.substring(idStart, idEnd);
    }
}
