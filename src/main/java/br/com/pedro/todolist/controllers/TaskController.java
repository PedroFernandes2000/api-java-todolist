package br.com.pedro.todolist.controllers;

import br.com.pedro.todolist.models.Task;
import br.com.pedro.todolist.services.TaskService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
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
    public Task getTask(@PathVariable Integer id) {
        return taskService.getTask(id);
    }

    @PatchMapping("/tasks/{id}")
    public Task modifTask(@RequestBody Task newTask, @PathVariable Integer id) {
        return taskService.modifTask(newTask, id);
    }

    @PatchMapping("/tasks/tocomplet/{id}")
    public Task completTask(@PathVariable Integer id) {
        return taskService.completTask(id);
    }

    @GetMapping("/tasks/completed")
    public List<Task> getCompletedTasks(@RequestParam(defaultValue = "1") Boolean completed) {
        return taskService.getCompletedTasks(completed);
    }

    @GetMapping("/tasks/status")
    public ResponseEntity<Map<String, Object>> getCompletosPorCentos() {
        BigDecimal percentage = taskService.completosPorCento();

        Map<String, Object> response = new HashMap<>();
        response.put("percentage", percentage);
        response.put("formatted", String.format("%.2f%%", percentage));
        response.put("totalTasks", taskService.getAllTasks().size());


        long completedCount = taskService.getAllTasks().stream()
                .filter(Task::getCompleted)
                .count();
        response.put("completedTasks", completedCount);

        return ResponseEntity.ok(response);
    }

}
