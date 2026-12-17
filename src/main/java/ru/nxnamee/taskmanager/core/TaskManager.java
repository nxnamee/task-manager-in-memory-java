package ru.nxnamee.taskmanager.core;

import ru.nxnamee.taskmanager.domain.Task;
import ru.nxnamee.taskmanager.domain.TaskRepository;
import ru.nxnamee.taskmanager.domain.Skill;
import ru.nxnamee.taskmanager.domain.SkillRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TaskManager {
    private final TaskRepository taskRepository;
    private final SkillRepository skillRepository;

    public TaskManager(TaskRepository taskRepository, SkillRepository skillRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository);
        this.skillRepository = Objects.requireNonNull(skillRepository);
    }

    public Task addTask(String title, String description, int skillId, int xpReward) {
        String normalizedTitle = requireTitle(title);
        if (xpReward < 1 || xpReward > 1000) {
            throw new IllegalArgumentException("Награда должна быть от 1 до 1000 XP.");
        }
        if (skillRepository.findSkillById(skillId).isEmpty()) {
            throw new IllegalArgumentException("Выбранный навык не найден.");
        }
        return taskRepository.create(
                normalizedTitle,
                normalizeDescription(description),
                skillId,
                xpReward
        );
    }

    public Task addTask(String title, String description) {
        Skill skill = skillRepository.findAllSkills().stream()
                .findFirst()
                .orElseGet(() -> skillRepository.createSkill("Общие"));
        return addTask(title, description, skill.getId(), 10);
    }

    public Skill addSkill(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название навыка не может быть пустым.");
        }
        String normalizedName = name.trim();
        if (normalizedName.length() > 50) {
            throw new IllegalArgumentException("Название навыка не должно превышать 50 символов.");
        }
        boolean alreadyExists = skillRepository.findAllSkills().stream()
                .anyMatch(skill -> skill.getName().equalsIgnoreCase(normalizedName));
        if (alreadyExists) {
            throw new IllegalArgumentException("Такой навык уже существует.");
        }
        return skillRepository.createSkill(normalizedName);
    }

    public List<Skill> getSkills() {
        return skillRepository.findAllSkills();
    }

    public long getTotalExperience() {
        return taskRepository.getTotalExperience();
    }

    public LevelProgress getCharacterProgress() {
        return LevelProgress.fromTotalExperience(getTotalExperience());
    }

    public List<SkillProgress> getSkillProgress() {
        return skillRepository.findAllSkills().stream()
                .map(skill -> new SkillProgress(
                        skill,
                        LevelProgress.fromTotalExperience(skill.getTotalExperience())
                ))
                .toList();
    }

    public List<Task> getTasks() {
        return taskRepository.findAll();
    }

    public Optional<Task> findTask(int id) {
        return taskRepository.findById(id);
    }

    public boolean updateTask(int id, String title, String description) {
        Optional<Task> task = findTask(id);
        if (task.isEmpty()) {
            return false;
        }
        Task existingTask = task.get();
        existingTask.update(requireTitle(title), normalizeDescription(description));
        return taskRepository.update(existingTask);
    }

    public boolean completeTask(int id) {
        return taskRepository.completeTask(id);
    }

    public boolean deleteTask(int id) {
        return taskRepository.deleteById(id);
    }

    private String requireTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название задачи не может быть пустым.");
        }
        return title.trim();
    }

    private String normalizeDescription(String description) {
        return description == null ? "" : description.trim();
    }
}
