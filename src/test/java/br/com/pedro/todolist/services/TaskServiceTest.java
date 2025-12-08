package br.com.pedro.todolist.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.pedro.todolist.models.Task;

public class TaskServiceTest {

    protected TaskService taskService;
    protected List<Task> tasks;


    @Test
    public void createTask_naoPodeSerNulo(){
        Task task = new Task(1, "","",false);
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
    void testCreateTask() {

    }

    @Test
    void testGetAllTasks() {

    }

    @Test
    void testGetCompletedTasks() {

    }

    @Test
    void testGetTask() {

    }

    @Test
    void testModifTask() {

    }


}
