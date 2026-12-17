package ru.nxnamee.taskmanager.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LevelProgressTest {
    @Test
    void firstLevelRequiresOneHundredExperience() {
        LevelProgress progress = LevelProgress.fromTotalExperience(99);

        assertEquals(1, progress.level());
        assertEquals(99, progress.experienceInLevel());
        assertEquals(100, progress.experienceForNextLevel());
        assertEquals(99, progress.getProgressPercent());
    }

    @Test
    void nextLevelRequiresMoreExperienceThanThePreviousOne() {
        LevelProgress levelTwo = LevelProgress.fromTotalExperience(100);
        LevelProgress almostLevelThree = LevelProgress.fromTotalExperience(299);
        LevelProgress levelThree = LevelProgress.fromTotalExperience(300);

        assertEquals(2, levelTwo.level());
        assertEquals(200, levelTwo.experienceForNextLevel());
        assertEquals(2, almostLevelThree.level());
        assertEquals(199, almostLevelThree.experienceInLevel());
        assertEquals(3, levelThree.level());
        assertEquals(300, levelThree.experienceForNextLevel());
    }
}
