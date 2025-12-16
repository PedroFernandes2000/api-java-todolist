package br.com.pedro.todolist.models;

public class Task {

    private Integer id;
    private String title;
    private String description;
    private Boolean completed;

    public Task(Integer id, String title, String description, Boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
    }

    public int getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    public String getDescription() {
        return this.description;
    }

    public Boolean getCompleted(){
        return this.completed;
    }

    public void setId(int id){
        this.id = id;
    }

    public void setId(Long id){
        this.id = id.intValue();
    }

    public void setTitle(String title){
        this.title = title;
    }

    public void setDescription(String description){
        this.description = description;
    }

    public void setCompleted(Boolean completed){
        this.completed = completed;
    }
}
