package br.com.pedro.todolist.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import br.com.pedro.todolist.services.TaskService;

@Controller
public class TaskWebController {

    private final TaskService taskService; // Altere o nome para consistência

    // Construtor com injeção de dependência
    public TaskWebController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/")
    public String listarTasks(Model model) {
        model.addAttribute("listaTasks", taskService.getAllTasks());
        return "lista_tasks";
    }
}
