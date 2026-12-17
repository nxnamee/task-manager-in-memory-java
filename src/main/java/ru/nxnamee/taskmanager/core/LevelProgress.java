package ru.nxnamee.taskmanager.core;

public record LevelProgress(int level, long experienceInLevel, long experienceForNextLevel, long totalExperience) {
    public static LevelProgress fromTotalExperience(long totalExperience) {
        long remainingExperience = totalExperience;
        int level = 1;
        long experienceForNextLevel = 100;

        while (remainingExperience >= experienceForNextLevel) {
            remainingExperience -= experienceForNextLevel;
            level++;
            experienceForNextLevel = (long) level * 100;
        }

        return new LevelProgress(level, remainingExperience, experienceForNextLevel, totalExperience);
    }

    public int getProgressPercent() {
        return (int) (experienceInLevel * 100 / experienceForNextLevel);
    }
}
