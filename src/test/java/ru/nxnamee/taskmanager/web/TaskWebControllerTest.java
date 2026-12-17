package ru.nxnamee.taskmanager.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.nxnamee.taskmanager.core.TaskManager;
import ru.nxnamee.taskmanager.domain.Skill;
import ru.nxnamee.taskmanager.domain.SkillRepository;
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
    private Skill skill;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        skill = repository.createSkill("Фокус");
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TaskWebController(new TaskManager(repository, repository)))
                .build();
    }

    @Test
    void homePageRedirectsToTaskList() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"));
    }

    @Test
    void createsSkillAndRedirectsToList() throws Exception {
        mockMvc.perform(post("/skills").param("name", "Выносливость"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/tasks"))
                .andExpect(flash().attribute("success", "Навык добавлен."));

        org.junit.jupiter.api.Assertions.assertEquals(2, repository.findAllSkills().size());
    }

    @Test
    void createsTaskWithSelectedSkillAndExperienceReward() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", "Новая цель")
                        .param("description", "Описание")
                        .param("skillId", String.valueOf(skill.getId()))
                        .param("xpReward", "25"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Цель добавлена в журнал."));

        Task createdTask = repository.findAll().get(0);
        org.junit.jupiter.api.Assertions.assertEquals("Новая цель", createdTask.getTitle());
        org.junit.jupiter.api.Assertions.assertEquals(25, createdTask.getXpReward());
        org.junit.jupiter.api.Assertions.assertEquals(skill.getId(), createdTask.getSkillId());
    }

    @Test
    void rejectsBlankTaskTitleAndShowsError() throws Exception {
        mockMvc.perform(post("/tasks")
                        .param("title", " ")
                        .param("description", "Описание")
                        .param("skillId", String.valueOf(skill.getId()))
                        .param("xpReward", "10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Название задачи не может быть пустым."));

        org.junit.jupiter.api.Assertions.assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void awardsExperienceOnlyOnceWhenGoalIsCompleted() throws Exception {
        Task task = repository.create("Прочитать", "", skill.getId(), 30);

        mockMvc.perform(post("/tasks/{id}/complete", task.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("success", "Цель завершена: опыт начислен."));

        org.junit.jupiter.api.Assertions.assertEquals(30, repository.getTotalExperience());
        org.junit.jupiter.api.Assertions.assertEquals(30, repository.findAllSkills().get(0).getTotalExperience());

        mockMvc.perform(post("/tasks/{id}/complete", task.getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attribute("error", "Цель уже завершена или не найдена."));

        org.junit.jupiter.api.Assertions.assertEquals(30, repository.getTotalExperience());
    }

    private static class InMemoryTaskRepository implements TaskRepository, SkillRepository {
        private final Map<Integer, Task> tasks = new LinkedHashMap<>();
        private final Map<Integer, Skill> skills = new LinkedHashMap<>();
        private int nextId = 1;
        private int nextSkillId = 1;
        private long totalExperience;

        @Override
        public Task create(String title, String description, int skillId, int xpReward) {
            Skill selectedSkill = skills.get(skillId);
            Task task = new Task(nextId++, title, description, skillId, selectedSkill.getName(), xpReward, false);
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
        public boolean completeTask(int id) {
            Task task = tasks.get(id);
            if (task == null || task.isCompleted()) {
                return false;
            }
            task.markCompleted();
            totalExperience += task.getXpReward();
            Skill skill = skills.get(task.getSkillId());
            skills.put(skill.getId(), new Skill(
                    skill.getId(),
                    skill.getName(),
                    skill.getTotalExperience() + task.getXpReward()
            ));
            return true;
        }

        @Override
        public long getTotalExperience() {
            return totalExperience;
        }

        @Override
        public boolean deleteById(int id) {
            return tasks.remove(id) != null;
        }

        @Override
        public Skill createSkill(String name) {
            Skill skill = new Skill(nextSkillId++, name, 0);
            skills.put(skill.getId(), skill);
            return skill;
        }

        @Override
        public Optional<Skill> findSkillById(int id) {
            return Optional.ofNullable(skills.get(id));
        }

        @Override
        public List<Skill> findAllSkills() {
            return List.copyOf(skills.values());
        }

        private void save(Task task) {
            tasks.put(task.getId(), task);
        }
    }
}
