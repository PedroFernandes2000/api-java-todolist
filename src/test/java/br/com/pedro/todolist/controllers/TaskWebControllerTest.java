package br.com.pedro.todolist.controllers;

import br.com.pedro.todolist.models.Task;
import br.com.pedro.todolist.services.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskWebController.class)
@ExtendWith(MockitoExtension.class)
public class TaskWebControllerTest {

    @Autowired
    private MockMvc mockMvc; // Classe que simula requisições HTTP

    @MockBean
    private TaskService taskService; // Mock do serviço

    @Test
    void listarTasks_deveRetornarViewComListaDeTasks() throws Exception {
        // Arrange: preparar dados de teste
        Task task1 = new Task(1, "Comprar leite", "Ir ao mercado", false);
        Task task2 = new Task(2, "Estudar Spring", "Fazer exercícios", true);
        List<Task> tasks = Arrays.asList(task1, task2);

        // Configurar comportamento do mock
        when(taskService.getAllTasks()).thenReturn(tasks);

        // Act & Assert: simular requisição e verificar resultados
        mockMvc.perform(get("/"))
                .andExpect(status().isOk()) // Status HTTP 200
                .andExpect(view().name("lista_tasks")) // View retornada
                .andExpect(model().attributeExists("listaTasks")) // Atributo existe no model
                .andExpect(model().attribute("listaTasks", hasSize(2))) // Lista tem 2 elementos
                .andExpect(model().attribute("listaTasks", hasItem(
                        allOf(
                                hasProperty("id", is(1)),
                                hasProperty("title", is("Comprar leite")),
                                hasProperty("completed", is(false))
                        )
                )));
    }

    @Test
    void listarTasks_quandoNaoHaTasksDeveRetornarViewComListaVazia() throws Exception {
        // Arrange: lista vazia
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("lista_tasks"))
                .andExpect(model().attribute("listaTasks", hasSize(0)))
                .andExpect(model().attribute("listaTasks", empty()));
    }

    @Test
    void listarTasks_deveUsarTemplateCorreto() throws Exception {
        // Arrange
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("lista_tasks")) // Verifica nome do template
                .andExpect(forwardedUrl(null)) // Não é redirect
                .andExpect(model().size(1)); // Apenas um atributo no model
    }
}