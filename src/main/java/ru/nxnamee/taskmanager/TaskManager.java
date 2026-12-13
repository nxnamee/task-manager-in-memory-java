package ru.nxnamee.taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    public Task addTask(String title, String description) {
        String normalizedTitle = requireTitle(title);
        Task task = new Task(nextId++, normalizedTitle, normalizeDescription(description));
        tasks.add(task);
        return task;
    }

    public List<Task> getTasks() {
        return List.copyOf(tasks);
    }

    public Optional<Task> findTask(int id) {
        return tasks.stream().filter(task -> task.getId() == id).findFirst();
    }

    public boolean updateTask(int id, String title, String description) {
        Optional<Task> task = findTask(id);
        if (task.isEmpty()) {
            return false;
        }
        task.get().update(requireTitle(title), normalizeDescription(description));
        return true;
    }

    public boolean completeTask(int id) {
        Optional<Task> task = findTask(id);
        if (task.isEmpty()) {
            return false;
        }
        task.get().markCompleted();
        return true;
    }

    public boolean deleteTask(int id) {
        return tasks.removeIf(task -> task.getId() == id);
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
