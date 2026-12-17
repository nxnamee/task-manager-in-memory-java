package ru.nxnamee.taskmanager.core;

import ru.nxnamee.taskmanager.domain.Skill;

public record SkillProgress(Skill skill, LevelProgress progress) {
}
