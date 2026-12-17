package ru.nxnamee.taskmanager.cli;

import ru.nxnamee.taskmanager.config.DatabaseConfig;
import ru.nxnamee.taskmanager.core.TaskManager;
import ru.nxnamee.taskmanager.domain.Task;
import ru.nxnamee.taskmanager.domain.TaskRepositoryException;
import ru.nxnamee.taskmanager.postgres.PostgresTaskRepository;

import java.util.Optional;
import java.util.Scanner;

public class Main {
    private final Scanner scanner = new Scanner(System.in);
    private final TaskManager taskManager;

    private Main(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    public static void main(String[] args) {
        try {
            DatabaseConfig config = DatabaseConfig.fromEnvironment();
            PostgresTaskRepository repository = new PostgresTaskRepository(config);
            repository.initializeSchema();
            new Main(new TaskManager(repository, repository)).run();
        } catch (IllegalStateException | TaskRepositoryException exception) {
            System.err.println("Не удалось запустить приложение: " + exception.getMessage());
            System.exit(1);
        }
    }

    private void run() {
        System.out.println("Менеджер задач. Данные сохраняются в PostgreSQL.");
        while (true) {
            printMenu();
            int choice = readInteger("Выберите действие: ");
            switch (choice) {
                case 1 -> addTask();
                case 2 -> listTasks();
                case 3 -> showTask();
                case 4 -> editTask();
                case 5 -> completeTask();
                case 6 -> deleteTask();
                case 0 -> {
                    System.out.println("Работа завершена.");
                    return;
                }
                default -> System.out.println("Нет такого пункта меню.");
            }
        }
    }

    private void printMenu() {
        System.out.println("""

                1. Добавить задачу
                2. Показать все задачи
                3. Показать задачу
                4. Изменить задачу
                5. Отметить задачу выполненной
                6. Удалить задачу
                0. Выход""");
    }

    private void addTask() {
        String title = readLine("Название: ");
        String description = readLine("Описание: ");
        try {
            Task task = taskManager.addTask(title, description);
            System.out.println("Задача добавлена. ID: " + task.getId());
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private void listTasks() {
        if (taskManager.getTasks().isEmpty()) {
            System.out.println("Список задач пуст.");
            return;
        }
        for (Task task : taskManager.getTasks()) {
            printTaskSummary(task);
        }
    }

    private void showTask() {
        findTaskByInput().ifPresent(task -> {
            printTaskSummary(task);
            System.out.println("Описание: " + (task.getDescription().isBlank()
                    ? "нет" : task.getDescription()));
        });
    }

    private void editTask() {
        int id = readInteger("ID задачи: ");
        if (taskManager.findTask(id).isEmpty()) {
            System.out.println("Задача с таким ID не найдена.");
            return;
        }
        String title = readLine("Новое название: ");
        String description = readLine("Новое описание: ");
        try {
            taskManager.updateTask(id, title, description);
            System.out.println("Задача изменена.");
        } catch (IllegalArgumentException exception) {
            System.out.println(exception.getMessage());
        }
    }

    private void completeTask() {
        int id = readInteger("ID задачи: ");
        if (taskManager.completeTask(id)) {
            System.out.println("Задача отмечена выполненной.");
        } else {
            System.out.println("Задача с таким ID не найдена.");
        }
    }

    private void deleteTask() {
        int id = readInteger("ID задачи: ");
        if (taskManager.deleteTask(id)) {
            System.out.println("Задача удалена.");
        } else {
            System.out.println("Задача с таким ID не найдена.");
        }
    }

    private Optional<Task> findTaskByInput() {
        int id = readInteger("ID задачи: ");
        Optional<Task> task = taskManager.findTask(id);
        if (task.isEmpty()) {
            System.out.println("Задача с таким ID не найдена.");
        }
        return task;
    }

    private int readInteger(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private void printTaskSummary(Task task) {
        String status = task.isCompleted() ? "выполнена" : "не выполнена";
        System.out.printf("#%d [%s] %s%n", task.getId(), status, task.getTitle());
    }
}
