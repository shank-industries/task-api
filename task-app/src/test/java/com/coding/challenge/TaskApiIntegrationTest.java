package com.coding.challenge;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureWebTestClient
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class TaskApiIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void supportsCreateRetrieveUpdateAndDeleteLifecycle() {
        LocalDate dueDate = LocalDate.now().plusDays(5);

        Map<String, Object> createdTask = createTask("Initial title", "PENDING", dueDate);
        String taskId = (String) createdTask.get("id");

        webTestClient.get()
                .uri("/tasks/{id}", taskId)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(taskId)
                .jsonPath("$.title").isEqualTo("Initial title");

        webTestClient.put()
                .uri("/tasks/{id}", taskId)
                .bodyValue(Map.of(
                        "title", "Updated title",
                        "status", "DONE",
                        "due_date", dueDate.plusDays(1).toString()
                ))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Updated title")
                .jsonPath("$.status").isEqualTo("DONE")
                .jsonPath("$.due_date").isEqualTo(dueDate.plusDays(1).toString());

        webTestClient.delete()
                .uri("/tasks/{id}", taskId)
                .exchange()
                .expectStatus().isNoContent();

        webTestClient.get()
                .uri("/tasks/{id}", taskId)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void listsTasksSortedByDueDateAndFiltersByStatus() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        createTask("Later pending", "PENDING", tomorrow.plusDays(2));
        createTask("Done task", "DONE", tomorrow);
        createTask("Earlier pending", "PENDING", tomorrow.plusDays(1));

        webTestClient.get()
                .uri("/tasks?status=PENDING")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].title").isEqualTo("Earlier pending")
                .jsonPath("$[1].title").isEqualTo("Later pending");

        webTestClient.get()
                .uri("/tasks?status=PENDING&page=0&size=1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].title").isEqualTo("Earlier pending");
    }

    @Test
    void rejectsInvalidCreateRequest() {
        webTestClient.post()
                .uri("/tasks")
                .bodyValue(Map.of(
                        "title", "Past task",
                        "due_date", LocalDate.now().minusDays(1).toString()
                ))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.message").isEqualTo("Request validation failed");
    }

    private Map<String, Object> createTask(String title, String status, LocalDate dueDate) {
        Map<String, Object> body = Map.of(
                "title", title,
                "description", "integration-test",
                "status", status,
                "due_date", dueDate.toString()
        );

        Map<String, Object> responseBody = webTestClient.post()
                .uri("/tasks")
                .bodyValue(body)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .returnResult()
                .getResponseBody();

        assertThat(responseBody).isNotNull();
        return responseBody;
    }
}
