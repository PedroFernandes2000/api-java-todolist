package br.com.pedro.todolist.controllers;

import br.com.pedro.todolist.models.Task;
import br.com.pedro.todolist.services.TaskService;
import java.util.List;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class TaskController {

    private final TaskService taskService; // Declare como 'final'

    // Construtor com injeção de dependência
    public TaskController(TaskService taskService) {
        this.taskService = taskService; // O Spring coloca a instância aqui
    }

    @PostMapping("/tasks")
    public Task createNewTask(@RequestBody Task newTask) {
        return taskService.createTask(newTask);
    }

    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/tasks/{id}")
    public Task getTask(@PathVariable String id) {
        return taskService.getTask(Integer.parseInt(id));
    }

    @PatchMapping("/tasks/{id}")
    public Task modifTask(@RequestBody Task newTask, @PathVariable String id) {
        return taskService.modifTask(newTask, Integer.parseInt(id));
    }

    @PatchMapping("/tasks/tocomplet/{id}")
    public Task completTask(@PathVariable String id) {
        return taskService.completTask(Integer.parseInt(id));
    }

    @GetMapping("/tasks/completed")
    public List<Task> getCompletedTasks(@RequestParam(defaultValue = "1") String completed) {
        boolean isCompleted = "1".equals(completed);
        return taskService.getCompletedTasks(isCompleted);
    }

}
