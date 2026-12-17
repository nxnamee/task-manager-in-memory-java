package ru.nxnamee.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.nxnamee.taskmanager.core.TaskManager;
import ru.nxnamee.taskmanager.domain.TaskRepository;
import ru.nxnamee.taskmanager.postgres.PostgresTaskRepository;

@Configuration
public class TaskManagerConfiguration {
    @Bean
    public TaskRepository taskRepository() {
        PostgresTaskRepository repository =
                new PostgresTaskRepository(DatabaseConfig.fromEnvironment());
        repository.initializeSchema();
        return repository;
    }

    @Bean
    public TaskManager taskManager(TaskRepository taskRepository) {
        return new TaskManager(taskRepository);
    }
}
