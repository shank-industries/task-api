package com.coding.challenge.task.service.impl;

import com.coding.challenge.task.model.Task;
import com.coding.challenge.task.model.TaskNotFoundException;
import com.coding.challenge.task.model.TaskStatus;
import com.coding.challenge.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DefaultTaskManagementServiceTest {

    private RecordingTaskRepository taskRepository;
    private DefaultTaskManagementService taskManagementService;

    @BeforeEach
    void setUp() {
        taskRepository = new RecordingTaskRepository();
        taskManagementService = new DefaultTaskManagementService(taskRepository);
    }

    @Test
    void createsTaskWithGeneratedIdAndDefaultStatus() {
        LocalDate dueDate = LocalDate.of(2026, 5, 20);

        Task created = taskManagementService.createTask("Build API", "Reactive service", null, dueDate);

        assertThat(created.getId()).isNotBlank();
        assertThat(created.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(created.getTitle()).isEqualTo("Build API");
        assertThat(taskRepository.lastSaved.getTitle()).isEqualTo("Build API");
    }

    @Test
    void getTaskThrowsWhenMissing() {
        assertThatThrownBy(() -> taskManagementService.getTask("missing"))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task with id 'missing' was not found");
    }

    @Test
    void updateOnlyAppliesNonNullFields() {
        taskRepository.put(task("task-1", "Old", "Old desc", TaskStatus.PENDING, LocalDate.of(2026, 5, 20)));

        Task updated = taskManagementService.updateTask("task-1", "New", null, TaskStatus.DONE, null);

        assertThat(updated.getTitle()).isEqualTo("New");
        assertThat(updated.getDescription()).isEqualTo("Old desc");
        assertThat(updated.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(updated.getDueDate()).isEqualTo(LocalDate.of(2026, 5, 20));
    }

    @Test
    void updateThrowsWhenMissing() {
        assertThatThrownBy(() -> taskManagementService.updateTask("missing", "x", null, null, null))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void deleteThrowsWhenMissing() {
        assertThatThrownBy(() -> taskManagementService.deleteTask("missing"))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void deleteRemovesTask() {
        taskRepository.put(task("task-1", "Delete me", null, TaskStatus.PENDING, LocalDate.of(2026, 5, 20)));

        taskManagementService.deleteTask("task-1");

        assertThat(taskRepository.tasks).doesNotContainKey("task-1");
    }

    @Test
    void listsAllSortedByDueDate() {
        taskRepository.put(task("a", "A", null, TaskStatus.PENDING, LocalDate.of(2026, 5, 20)));
        taskRepository.put(task("b", "B", null, TaskStatus.PENDING, LocalDate.of(2026, 5, 18)));
        taskRepository.put(task("c", "C", null, TaskStatus.DONE, LocalDate.of(2026, 5, 19)));

        List<Task> all = taskManagementService.listTasks(null, null, null);

        assertThat(all).extracting(Task::getId).containsExactly("b", "c", "a");
    }

    @Test
    void listsByStatusAndPagination() {
        taskRepository.put(task("a", "A", null, TaskStatus.PENDING, LocalDate.of(2026, 5, 20)));
        taskRepository.put(task("b", "B", null, TaskStatus.PENDING, LocalDate.of(2026, 5, 18)));
        taskRepository.put(task("c", "C", null, TaskStatus.DONE, LocalDate.of(2026, 5, 19)));
        taskRepository.put(task("d", "D", null, TaskStatus.PENDING, LocalDate.of(2026, 5, 21)));

        List<Task> page = taskManagementService.listTasks(TaskStatus.PENDING, 1, 1);

        assertThat(page).extracting(Task::getId).containsExactly("a");
    }

    private static Task task(String id, String title, String desc, TaskStatus status, LocalDate dueDate) {
        return new Task(id, title, desc, status, dueDate);
    }

    private static final class RecordingTaskRepository implements TaskRepository {

        private final Map<String, Task> tasks = new LinkedHashMap<>();
        private Task lastSaved;

        private void put(Task task) {
            tasks.put(task.getId(), task);
        }

        @Override
        public List<Task> findByStatus(TaskStatus status, Sort sort) {
            return sorted(filterByStatus(status), sort);
        }

        @Override
        public List<Task> findByStatus(TaskStatus status, Pageable pageable) {
            return paginate(sorted(filterByStatus(status), pageable.getSort()), pageable);
        }

        private List<Task> filterByStatus(TaskStatus status) {
            return tasks.values().stream().filter(t -> t.getStatus() == status).toList();
        }

        private List<Task> sorted(List<Task> source, Sort sort) {
            List<Task> copy = new ArrayList<>(source);
            Comparator<Task> comparator = null;
            for (Sort.Order order : sort) {
                Comparator<Task> next = byProperty(order.getProperty());
                if (order.isDescending()) {
                    next = next.reversed();
                }
                comparator = comparator == null ? next : comparator.thenComparing(next);
            }
            if (comparator != null) {
                copy.sort(comparator);
            }
            return copy;
        }

        @SuppressWarnings("unchecked")
        private Comparator<Task> byProperty(String property) {
            Function<Task, Comparable<Object>> extractor = switch (property) {
                case "dueDate" -> task -> (Comparable<Object>) (Object) task.getDueDate();
                case "id" -> task -> (Comparable<Object>) (Object) task.getId();
                case "title" -> task -> (Comparable<Object>) (Object) task.getTitle();
                default -> throw new UnsupportedOperationException("Unsupported sort property: " + property);
            };
            return Comparator.comparing(extractor);
        }

        private List<Task> paginate(List<Task> sorted, Pageable pageable) {
            int from = (int) Math.min(pageable.getOffset(), sorted.size());
            int to = Math.min(from + pageable.getPageSize(), sorted.size());
            return sorted.subList(from, to);
        }

        @Override
        public <S extends Task> S save(S task) {
            lastSaved = task;
            tasks.put(task.getId(), task);
            return task;
        }

        @Override
        public Optional<Task> findById(String s) {
            return Optional.ofNullable(tasks.get(s));
        }

        @Override
        public boolean existsById(String s) {
            return tasks.containsKey(s);
        }

        @Override
        public List<Task> findAll() {
            return new ArrayList<>(tasks.values());
        }

        @Override
        public List<Task> findAll(Sort sort) {
            return sorted(findAll(), sort);
        }

        @Override
        public Page<Task> findAll(Pageable pageable) {
            List<Task> sorted = sorted(findAll(), pageable.getSort());
            return new PageImpl<>(paginate(sorted, pageable), pageable, sorted.size());
        }

        @Override
        public void deleteById(String s) {
            tasks.remove(s);
        }

        @Override
        public long count() {
            return tasks.size();
        }

        // Unused JpaRepository surface — minimal stubs to satisfy the interface.
        @Override public List<Task> findAllById(Iterable<String> strings) { return List.of(); }
        @Override public <S extends Task> List<S> saveAll(Iterable<S> entities) {
            List<S> out = new ArrayList<>();
            for (S e : entities) { out.add(save(e)); }
            return out;
        }
        @Override public void flush() { }
        @Override public <S extends Task> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends Task> List<S> saveAllAndFlush(Iterable<S> entities) { return saveAll(entities); }
        @Override public void deleteAllInBatch(Iterable<Task> entities) { entities.forEach(e -> deleteById(e.getId())); }
        @Override public void deleteAllByIdInBatch(Iterable<String> strings) { strings.forEach(this::deleteById); }
        @Override public void deleteAllInBatch() { tasks.clear(); }
        @Override public Task getOne(String s) { return tasks.get(s); }
        @Override public Task getById(String s) { return tasks.get(s); }
        @Override public Task getReferenceById(String s) { return tasks.get(s); }
        @Override public void delete(Task entity) { deleteById(entity.getId()); }
        @Override public void deleteAllById(Iterable<? extends String> strings) { strings.forEach(this::deleteById); }
        @Override public void deleteAll(Iterable<? extends Task> entities) { entities.forEach(this::delete); }
        @Override public void deleteAll() { tasks.clear(); }
        @Override public <S extends Task> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends Task> List<S> findAll(Example<S> example) { return List.of(); }
        @Override public <S extends Task> List<S> findAll(Example<S> example, Sort sort) { return List.of(); }
        @Override public <S extends Task> Page<S> findAll(Example<S> example, Pageable pageable) { return new PageImpl<>(Collections.emptyList()); }
        @Override public <S extends Task> long count(Example<S> example) { return 0; }
        @Override public <S extends Task> boolean exists(Example<S> example) { return false; }
        @Override public <S extends Task, R> R findBy(Example<S> example, Function<org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
    }
}
