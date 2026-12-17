package ru.nxnamee.taskmanager.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.nxnamee.taskmanager.core.TaskManager;
import ru.nxnamee.taskmanager.postgres.PostgresTaskRepository;

@Configuration
public class TaskManagerConfiguration {
    @Bean
    public PostgresTaskRepository taskRepository() {
        PostgresTaskRepository repository =
                new PostgresTaskRepository(DatabaseConfig.fromEnvironment());
        repository.initializeSchema();
        return repository;
    }

    @Bean
    public TaskManager taskManager(PostgresTaskRepository repository) {
        return new TaskManager(repository, repository);
    }
}
