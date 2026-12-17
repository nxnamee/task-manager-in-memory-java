package ru.nxnamee.taskmanager.domain;

public class Skill {
    private final int id;
    private final String name;
    private final long totalExperience;

    public Skill(int id, String name, long totalExperience) {
        this.id = id;
        this.name = name;
        this.totalExperience = totalExperience;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public long getTotalExperience() {
        return totalExperience;
    }
}
