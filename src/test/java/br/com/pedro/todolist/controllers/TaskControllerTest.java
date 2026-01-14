package br.com.pedro.todolist.controllers;

import br.com.pedro.todolist.models.Task;
import br.com.pedro.todolist.services.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
public class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Autowired
    private ObjectMapper objectMapper;

    private Task task1;
    private Task task2;
    private Task taskConcluida;

    @BeforeEach
    public void setUp() {
        task1 = new Task(1, "Estudar Java", "Estudar collections", false);
        task2 = new Task(2, "Fazer compras", "Comprar leite e pão", false);
        taskConcluida = new Task(3, "Reunião", "Daily meeting", true);
    }

    // ============================================
    // TESTE: createNewTask (POST /tasks)
    // ============================================

    @Test
    void createNewTask_deveRetornarTaskCriada() throws Exception {
        // Arrange
        Task novaTask = new Task(1, "Nova Tarefa", "Descrição", false);
        Task taskCriada = new Task(1, "Nova Tarefa", "Descrição", false);

        when(taskService.createTask(any(Task.class))).thenReturn(taskCriada);

        // Act & Assert
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novaTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("Nova Tarefa")))
                .andExpect(jsonPath("$.completed", is(false)));

        verify(taskService, times(1)).createTask(any(Task.class));
    }

    // ============================================
    // TESTE: getAllTasks (GET /tasks)
    // ============================================

    @Test
    void getAllTasks_deveRetornarListaDeTasks() throws Exception {
        // Arrange
        List<Task> tasks = Arrays.asList(task1, task2, taskConcluida);
        when(taskService.getAllTasks()).thenReturn(tasks);

        // Act & Assert
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].title", is("Estudar Java")))
                .andExpect(jsonPath("$[1].title", is("Fazer compras")))
                .andExpect(jsonPath("$[2].completed", is(true)));
    }

    @Test
    void getAllTasks_quandoNaoHaTasks_deveRetornarListaVazia() throws Exception {
        // Arrange
        when(taskService.getAllTasks()).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)))
                .andExpect(jsonPath("$", empty()));
    }

    // ============================================
    // TESTE: getTask (GET /tasks/{id})
    // ============================================

    @Test
    void getTask_comIdValido_deveRetornarTask() throws Exception {
        // Arrange
        when(taskService.getTask(1)).thenReturn(task1);

        // Act & Assert
        mockMvc.perform(get("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.title", is("Estudar Java")));

        verify(taskService, times(1)).getTask(1);
    }


    @Test
    void getTask_comIdNaoNumerico_deveRetornarErro() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/tasks/abc"))
                .andExpect(status().isBadRequest()); // NumberFormatException
    }

    // ============================================
    // TESTE: modifTask (PATCH /tasks/{id})
    // ============================================

    @Test
    void modifTask_deveAtualizarTaskExistente() throws Exception {
        // Arrange
        Task atualizacao = new Task(1, "Título Atualizado", null, true);
        Task taskAtualizada = new Task(1, "Título Atualizado", "Estudar collections", true);

        when(taskService.modifTask(any(Task.class), eq(1))).thenReturn(taskAtualizada);

        // Act & Assert
        mockMvc.perform(patch("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizacao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Título Atualizado")))
                .andExpect(jsonPath("$.completed", is(true)));
    }


    // ============================================
    // TESTE: completTask (PATCH /tasks/tocomplet/{id})
    // ============================================

    @Test
    void completTask_deveMarcarTaskComoConcluida() throws Exception {
        // Arrange
        Task taskConcluida = new Task(1, "Estudar Java", "Estudar collections", true);

        when(taskService.completTask(1)).thenReturn(taskConcluida);

        // Act & Assert
        mockMvc.perform(patch("/tasks/tocomplet/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed", is(true)));
    }

    // ============================================
    // TESTE: getCompletedTasks (GET /tasks/completed)
    // ============================================

    @Test
    void getCompletedTasks_comParametro1_deveRetornarTasksConcluidas() throws Exception {
        // Arrange
        List<Task> concluidas = Collections.singletonList(taskConcluida);

        when(taskService.getCompletedTasks(true)).thenReturn(concluidas);

        // Act & Assert
        mockMvc.perform(get("/tasks/completed?completed=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].completed", is(true)));

        verify(taskService, times(1)).getCompletedTasks(true);
    }

    @Test
    void getCompletedTasks_comParametro0_deveRetornarTasksPendentes() throws Exception {
        // Arrange
        List<Task> pendentes = Arrays.asList(task1, task2);

        when(taskService.getCompletedTasks(false)).thenReturn(pendentes);

        // Act & Assert
        mockMvc.perform(get("/tasks/completed?completed=0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].completed", is(false)))
                .andExpect(jsonPath("$[1].completed", is(false)));
    }

    @Test
    void getCompletedTasks_semParametro_deveUsarValorPadrao1() throws Exception {
        // Arrange
        when(taskService.getCompletedTasks(true)).thenReturn(Collections.singletonList(taskConcluida));

        // Act & Assert
        mockMvc.perform(get("/tasks/completed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].completed", is(true)));

        verify(taskService, times(1)).getCompletedTasks(true);
    }

    @Test
    void getCompletedTasks_comParametroInvalido_deveRetornarListaVazia() throws Exception {
        // Arrange
        // "sim".equals("1") -> false, então busca tasks não concluídas
        when(taskService.getCompletedTasks(false)).thenReturn(Collections.emptyList());

        // Act & Assert
        mockMvc.perform(get("/tasks/completed?completed=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ============================================
    // TESTES ADICIONAIS PARA COMPLETAR OS MÉTODOS
    // ============================================

    @Test
    void testCreateNewTask_naoPodeSerNulo() throws Exception {
        // Arrange
        Task novaTask = new Task(1, "Tarefa", "Descrição", false);
        when(taskService.createTask(any(Task.class))).thenReturn(novaTask);

        // Act & Assert
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(novaTask)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").exists())
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void testModifTask_deveAtualizarApenasCamposNaoNulos() throws Exception {
        // Arrange
        Task atualizacaoParcial = new Task(1, null, "Nova descrição", null);
        Task taskAtualizada = new Task(1, "Estudar Java", "Nova descrição", false);

        when(taskService.modifTask(any(Task.class), eq(1))).thenReturn(taskAtualizada);

        // Act & Assert
        mockMvc.perform(patch("/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizacaoParcial)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description", is("Nova descrição")))
                .andExpect(jsonPath("$.title", is("Estudar Java"))); // Título não mudou
    }

    @Test
    void getCompletosPorCentos_deveArredondarCorretamente() throws Exception {
        // Arrange
        BigDecimal roundedPercentage = new BigDecimal("33.33");

        when(taskService.completosPorCento()).thenReturn(roundedPercentage);
        when(taskService.getAllTasks()).thenReturn(Arrays.asList(
                new Task(1, "T1", "D1", true),
                new Task(2, "T2", "D2", false),
                new Task(3, "T3", "D3", false)
        ));

        // Act & Assert
        mockMvc.perform(get("/tasks/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedTasks", is(1)))
                .andExpect(jsonPath("$.formatted", is("33,33%")))
                .andExpect(jsonPath("$.percentage", is(33.33)))
                .andExpect(jsonPath("$.totalTasks", is(3)));
    }

    @Test
    void getCompletosPorCentos_comListaVazia() throws Exception {
        // Arrange
        when(taskService.completosPorCento())
                .thenReturn(new BigDecimal("0.00"));

        when(taskService.getAllTasks())
                .thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/tasks/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedTasks").value(0))
                .andExpect(jsonPath("$.formatted").value("0,00%"))
                .andExpect(jsonPath("$.percentage").value(0.0))
                .andExpect(jsonPath("$.totalTasks").value(0));
    }

}