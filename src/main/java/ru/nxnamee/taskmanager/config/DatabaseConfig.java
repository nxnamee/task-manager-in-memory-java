package ru.nxnamee.taskmanager.config;

public final class DatabaseConfig {
    private static final String DEFAULT_URL =
            "jdbc:postgresql://localhost:5432/task_manager";

    private final String url;
    private final String username;
    private final String password;

    private DatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConfig fromEnvironment() {
        String url = System.getenv("TASK_MANAGER_DB_URL");
        if (url == null || url.isBlank()) {
            url = DEFAULT_URL;
        }
        return new DatabaseConfig(
                url,
                requiredEnvironmentVariable("TASK_MANAGER_DB_USERNAME"),
                optionalEnvironmentVariable("TASK_MANAGER_DB_PASSWORD")
        );
    }

    public String url() {
        return url;
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    private static String requiredEnvironmentVariable(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Не задана переменная окружения " + name + ".");
        }
        return value;
    }

    private static String optionalEnvironmentVariable(String name) {
        String value = System.getenv(name);
        return value == null ? "" : value;
    }
}
