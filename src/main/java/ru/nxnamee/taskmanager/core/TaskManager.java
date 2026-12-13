package ru.nxnamee.taskmanager.core;

import ru.nxnamee.taskmanager.domain.Task;
import ru.nxnamee.taskmanager.domain.TaskRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class TaskManager {
    private final TaskRepository taskRepository;

    public TaskManager(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository);
    }

    public Task addTask(String title, String description) {
        String normalizedTitle = requireTitle(title);
        return taskRepository.create(normalizedTitle, normalizeDescription(description));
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
        Optional<Task> task = findTask(id);
        if (task.isEmpty()) {
            return false;
        }
        Task existingTask = task.get();
        existingTask.markCompleted();
        return taskRepository.update(existingTask);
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
