package ru.nxnamee.taskmanager.domain;

import java.util.List;
import java.util.Optional;

public interface SkillRepository {
    Skill createSkill(String name);

    Optional<Skill> findSkillById(int id);

    List<Skill> findAllSkills();
}
