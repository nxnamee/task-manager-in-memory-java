package ru.nxnamee.taskmanager.domain;

public class TaskRepositoryException extends RuntimeException {
    public TaskRepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
