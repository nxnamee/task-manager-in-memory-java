package ru.nxnamee.taskmanager.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.nxnamee.taskmanager.core.TaskManager;
import ru.nxnamee.taskmanager.domain.Task;
import ru.nxnamee.taskmanager.domain.TaskRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TaskWebControllerTest {
    private MockMvc mockMvc;
    private InMemoryTaskRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TaskWebController(new TaskManager(repository)))
                .build();
    }

    @Test
    void homePageRedirectsToTaskList() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));
    }

    @Test
    void createsTaskAndRedirectsToList() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "Новая задача")
                        .param("description", "Описание"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"))
                .andExpect(flash().attribute("success", "Задача добавлена."));

        org.junit.jupiter.api.Assertions.assertEquals("Новая задача", repository.findAll().get(0).getTitle());
    }

    @Test
    void rejectsBlankTaskTitleAndShowsError() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", " ")
                        .param("description", "Описание"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Название задачи не может быть пустым."));

        org.junit.jupiter.api.Assertions.assertTrue(repository.findAll().isEmpty());
    }

    private static class InMemoryTaskRepository implements TaskRepository {
        private final Map<Integer, Task> tasks = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public Task create(String title, String description) {
            Task task = new Task(nextId++, title, description);
            save(task);
            return task;
        }

        @Override
        public Optional<Task> findById(int id) {
            return Optional.ofNullable(tasks.get(id));
        }

        @Override
        public List<Task> findAll() {
            return List.copyOf(tasks.values());
        }

        @Override
        public boolean update(Task task) {
            if (!tasks.containsKey(task.getId())) {
                return false;
            }
            save(task);
            return true;
        }

        @Override
        public boolean deleteById(int id) {
            return tasks.remove(id) != null;
        }

        private void save(Task task) {
            tasks.put(task.getId(), task);
        }
    }
}
