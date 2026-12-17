package ru.nxnamee.taskmanager.domain;

public class Task {
    private final int id;
    private final int skillId;
    private final String skillName;
    private final int xpReward;
    private String title;
    private String description;
    private boolean completed;

    public Task(
            int id,
            String title,
            String description,
            int skillId,
            String skillName,
            int xpReward,
            boolean completed
    ) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.skillId = skillId;
        this.skillName = skillName;
        this.xpReward = xpReward;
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

    public int getSkillId() {
        return skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public int getXpReward() {
        return xpReward;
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
