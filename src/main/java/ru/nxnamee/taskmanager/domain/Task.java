package ru.nxnamee.taskmanager.domain;

public class Task {
    private final int id;
    private String title;
    private String description;
    private boolean completed;

    public Task(int id, String title, String description) {
        this(id, title, description, false);
    }

    public Task(int id, String title, String description, boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void update(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void markCompleted() {
        completed = true;
    }
}
