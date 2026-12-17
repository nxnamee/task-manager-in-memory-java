package ru.nxnamee.taskmanager.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.nxnamee.taskmanager.core.SkillProgress;
import ru.nxnamee.taskmanager.core.TaskManager;
import ru.nxnamee.taskmanager.domain.Task;
import ru.nxnamee.taskmanager.domain.TaskRepositoryException;

import java.util.List;
import java.util.Optional;

@Controller
public class TaskWebController {
    private static final Logger logger = LoggerFactory.getLogger(TaskWebController.class);

    private final TaskManager taskManager;

    public TaskWebController(TaskManager taskManager) {
        this.taskManager = taskManager;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/tasks";
    }

    @GetMapping("/tasks")
    public String listTasks(@RequestParam(required = false) Integer skillId, Model model) {
        List<Task> allTasks = taskManager.getTasks();
        List<Task> tasks = allTasks;
        if (skillId != null) {
            tasks = tasks.stream().filter(task -> task.getSkillId() == skillId).toList();
        }
        List<SkillProgress> skillProgress = taskManager.getSkillProgress();
        model.addAttribute("tasks", tasks);
        model.addAttribute("totalTaskCount", allTasks.size());
        model.addAttribute("skills", taskManager.getSkills());
        model.addAttribute("skillProgress", skillProgress);
        model.addAttribute("selectedSkillId", skillId);
        model.addAttribute("progress", taskManager.getCharacterProgress());
        return "tasks";
    }

    @PostMapping("/skills")
    public String createSkill(
            @RequestParam String name,
            RedirectAttributes redirectAttributes
    ) {
        try {
            taskManager.addSkill(name);
            redirectAttributes.addFlashAttribute("success", "Навык добавлен.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks")
    public String createTask(
            @RequestParam String title,
            @RequestParam(defaultValue = "") String description,
            @RequestParam int skillId,
            @RequestParam int xpReward,
            RedirectAttributes redirectAttributes
    ) {
        try {
            taskManager.addTask(title, description, skillId, xpReward);
            redirectAttributes.addFlashAttribute("success", "Цель добавлена в журнал.");
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/tasks";
    }

    @GetMapping("/tasks/{id}/edit")
    public String editTask(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Task> task = taskManager.findTask(id);
        if (task.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Задача с таким ID не найдена.");
            return "redirect:/tasks";
        }
        model.addAttribute("task", task.get());
        return "edit-task";
    }

    @PostMapping("/tasks/{id}")
    public String updateTask(
            @PathVariable int id,
            @RequestParam String title,
            @RequestParam(defaultValue = "") String description,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (taskManager.updateTask(id, title, description)) {
                redirectAttributes.addFlashAttribute("success", "Задача обновлена.");
            } else {
                redirectAttributes.addFlashAttribute("error", "Задача с таким ID не найдена.");
            }
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/tasks/" + id + "/edit";
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/complete")
    public String completeTask(@PathVariable int id, RedirectAttributes redirectAttributes) {
        if (taskManager.completeTask(id)) {
            redirectAttributes.addFlashAttribute("success", "Цель завершена: опыт начислен.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Цель уже завершена или не найдена.");
        }
        return "redirect:/tasks";
    }

    @PostMapping("/tasks/{id}/delete")
    public String deleteTask(@PathVariable int id, RedirectAttributes redirectAttributes) {
        if (taskManager.deleteTask(id)) {
            redirectAttributes.addFlashAttribute("success", "Задача удалена.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Задача с таким ID не найдена.");
        }
        return "redirect:/tasks";
    }

    @ExceptionHandler(TaskRepositoryException.class)
    public String handleRepositoryError(TaskRepositoryException exception, Model model) {
        logger.error("Task storage operation failed", exception);
        model.addAttribute(
                "errorMessage",
                "Не удалось выполнить операцию с базой данных. Проверьте подключение и повторите попытку."
        );
        return "database-error";
    }
}
