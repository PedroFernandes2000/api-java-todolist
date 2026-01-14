package br.com.pedro.todolist.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import br.com.pedro.todolist.models.Task;

@Service
public class TaskService {
    private final AtomicLong indice = new AtomicLong();
    List<Task> tasks = new ArrayList<>();

    public Task createTask(Task newTask){
        newTask.setId(indice.incrementAndGet());
        tasks.add(newTask);
        return newTask;
    }

    public List<Task> getAllTasks(){
        return tasks != null ? tasks : List.of(
                new Task(0, "", "", false),
                new Task(1, "", "", false)
        );
    }

    public Task getTask(int id){
        return tasks.get(--id);
    }

    public Task modifTask(Task modfiedTask, int id){
        
        id--;
        if (id >= tasks.size() || id < 0) {
            throw new IllegalArgumentException("Tarefa com ID " + id + " não encontrada.");
        }

        Task task = tasks.get(id);
        if (modfiedTask.getTitle() != null) {
            task.setTitle(modfiedTask.getTitle());
        }

        if (modfiedTask.getDescription() != null) {
            task.setDescription(modfiedTask.getDescription());
        }

        if (modfiedTask.getCompleted() != null) {
            task.setCompleted(modfiedTask.getCompleted());
        }

        tasks.remove(id);
        tasks.add(id, task);

        return task;
    }

    public Task completTask(int id){

        Task task = tasks.get(--id);
        task.setCompleted(true);
        tasks.remove(id);
        tasks.add(id, task);
        return task;
    }

    public List<Task> getCompletedTasks(boolean completed){
        List<Task> boolTasks = new ArrayList<>();
        
        for (Task task : tasks) {
            if (task.getCompleted() == completed) {
                boolTasks.add(task);
            }
        }
        return boolTasks;
    }

    public BigDecimal completosPorCento() {
        if (tasks == null || tasks.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        long completos = tasks.stream()
                .filter(task -> Boolean.TRUE.equals(task.getCompleted()))
                .count();

        return BigDecimal.valueOf(completos)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(tasks.size()), 2, RoundingMode.HALF_UP);
    }
}
