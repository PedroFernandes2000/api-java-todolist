package br.com.pedro.todolist.services;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.com.pedro.todolist.models.Task;

import static org.junit.jupiter.api.Assertions.*;

public class TaskServiceTest {

    protected TaskService taskService;

    @BeforeEach
    public void setUp() {
        taskService = new TaskService();  // Cria nova instância antes de cada teste
    }


    @Test
    public void createTask_naoPodeSerNulo(){
        Task task = new Task(null, "","",false);
        taskService = new TaskService();
        var result = taskService.createTask(task); 
        assertNotNull(result);
    }

    @Test
    public void createTask_deveSerExecutadoComSucesso(){
        // arrenge - organização
        
        Task task = new Task(1, "a","b",false);
        

        // act

        var sut = new TaskService();
        var result = sut.createTask(task);

        // assert

        assertEquals(task.getId(), result.getId());
        assertEquals(task.getTitle(), result.getTitle());
        assertEquals(task.getDescription(), result.getDescription());
        assertEquals(task.getCompleted(), result.getCompleted());


    }

    @Test
    void testGetAllTasks_deveRetornarLista() {
        // Arrange
        Task task1 = new Task(null, "Tarefa 1", "Descrição 1", false);
        Task task2 = new Task(null, "Tarefa 2", "Descrição 2", true);

        // Act
        taskService.createTask(task1);
        taskService.createTask(task2);
        List<Task> result = taskService.getAllTasks();

        // Assert
        assertInstanceOf(List.class, result);
        assertEquals(2, result.size());
        assertEquals("Tarefa 1", result.get(0).getTitle());
    }

    @Test
    void testGetCompletedTasks_deveRetornarSomenteConcluidas() {
        // Arrange
        taskService.createTask(new Task(null, "Tarefa 1", "Desc 1", false));
        taskService.createTask(new Task(null, "Tarefa 2", "Desc 2", true));
        taskService.createTask(new Task(null, "Tarefa 3", "Desc 3", true));
        taskService.createTask(new Task(null, "Tarefa 4", "Desc 4", false));

        // Act
        List<Task> completas = taskService.getCompletedTasks(true);
        List<Task> pendentes = taskService.getCompletedTasks(false);

        // Assert
        assertEquals(2, completas.size());
        assertEquals(2, pendentes.size());

        // Verifica se todas as completas estão realmente completas
        assertTrue(completas.stream().allMatch(Task::getCompleted));

        // Verifica se todas as pendentes não estão completas
        assertTrue(pendentes.stream().noneMatch(Task::getCompleted));
    }

    @Test
    void testGetTask_deveRetornarTarefaExistente() {
        // Arrange
        Task novaTask = new Task(0, "Tarefa Teste", "Descrição", false);
        Task created = taskService.createTask(novaTask);

        // Act
        Task result = taskService.getTask(1);

        // Assert
        assertNotNull(result);
        assertEquals(created.getId(), result.getId());
        assertEquals("Tarefa Teste", result.getTitle());
    }

    @Test
    void testGetTask_deveLancarExcecaoParaIdInvalido() {
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> {
            taskService.getTask(999);
        });
    }

    @Test
    void testModifTask_deveAtualizarTarefa() {
        // Arrange
        Task original = new Task(0, "Original", "Desc Original", false);
        taskService.createTask(original);

        Task modificacoes = new Task(null, "Modificado", "Desc Modificada", true);

        // Act
        Task result = taskService.modifTask(modificacoes, 1);

        // Assert
        assertEquals("Modificado", result.getTitle());
        assertEquals("Desc Modificada", result.getDescription());
        assertTrue(result.getCompleted());
    }

    @Test
    void testModifTask_deveAtualizarApenasCamposNaoNulos() {
        // Arrange
        Task original = new Task(0, "Original", "Desc Original", false);
        taskService.createTask(original);

        Task modificacoes = new Task(null, "Novo Título", null, null);

        // Act
        Task result = taskService.modifTask(modificacoes, 1);

        // Assert
        assertEquals("Novo Título", result.getTitle());
        assertEquals("Desc Original", result.getDescription());
        assertFalse(result.getCompleted());
    }


    @Test
    void completosPorCento_naoDeveSerNulo() {
        // Arrange & Act
        BigDecimal sut = taskService.completosPorCento();

        // Assert
        assertNotNull(sut);
    }

    @Test
    void completosPorCento_deveRetornarValorCorreto() {
        // Arrenge
        taskService.createTask(new Task(null, "","",true));
        taskService.createTask(new Task(null, "","",false));
        taskService.createTask(new Task(null, "","",false));

        // Act
        BigDecimal sut = taskService.completosPorCento();

        // Assert
        assertEquals(new BigDecimal("33.33"),sut);

    }
}
