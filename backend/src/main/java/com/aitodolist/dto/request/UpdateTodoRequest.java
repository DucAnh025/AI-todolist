package com.aitodolist.dto.request;

import com.aitodolist.entity.Priority;
import com.aitodolist.entity.TodoStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateTodoRequest {
    private String title;
    private String description;
    private Priority priority;
    
    @NotNull(message = "Status is required")
    private TodoStatus status;
    
    // Constructors
    public UpdateTodoRequest() {}
    
    public UpdateTodoRequest(String title, String description, Priority priority, TodoStatus status) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
    }
    
    // Getters and Setters
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Priority getPriority() {
        return priority;
    }
    
    public void setPriority(Priority priority) {
        this.priority = priority;
    }
    
    public TodoStatus getStatus() {
        return status;
    }
    
    public void setStatus(TodoStatus status) {
        this.status = status;
    }
}