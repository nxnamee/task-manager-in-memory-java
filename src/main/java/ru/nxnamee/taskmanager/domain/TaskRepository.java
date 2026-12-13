package ru.nxnamee.taskmanager.domain;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task create(String title, String description);

    Optional<Task> findById(int id);

    List<Task> findAll();

    boolean update(Task task);

    boolean deleteById(int id);
}
