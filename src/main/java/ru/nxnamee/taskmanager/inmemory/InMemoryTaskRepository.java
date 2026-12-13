package ru.nxnamee.taskmanager.inmemory;

import ru.nxnamee.taskmanager.domain.Task;
import ru.nxnamee.taskmanager.domain.TaskRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryTaskRepository implements TaskRepository {
    private final Map<Integer, Task> tasks = new LinkedHashMap<>();

    @Override
    public void save(Task task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public boolean deleteById(int id) {
        return tasks.remove(id) != null;
    }
}
