package com.aitodolist.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public class TodoListResponse {
    private Long id;
    private String title;
    private String goal;
    private Integer totalDays;
    private Integer taskDuration;
    private Integer totalTasks;
    private Integer completedTasks;
    private Double completionPercentage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long userId;
    private List<TodoResponse> todos;
    
    // Constructors
    public TodoListResponse() {}
    
    public TodoListResponse(Long id, String title, String goal, Integer totalDays, 
                           Integer taskDuration, Integer totalTasks, Integer completedTasks,
                           Double completionPercentage, LocalDateTime createdAt, 
                           LocalDateTime updatedAt, Long userId) {
        this.id = id;
        this.title = title;
        this.goal = goal;
        this.totalDays = totalDays;
        this.taskDuration = taskDuration;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.completionPercentage = completionPercentage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.userId = userId;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getGoal() {
        return goal;
    }
    
    public void setGoal(String goal) {
        this.goal = goal;
    }
    
    public Integer getTotalDays() {
        return totalDays;
    }
    
    public void setTotalDays(Integer totalDays) {
        this.totalDays = totalDays;
    }
    
    public Integer getTaskDuration() {
        return taskDuration;
    }
    
    public void setTaskDuration(Integer taskDuration) {
        this.taskDuration = taskDuration;
    }
    
    public Integer getTotalTasks() {
        return totalTasks;
    }
    
    public void setTotalTasks(Integer totalTasks) {
        this.totalTasks = totalTasks;
    }
    
    public Integer getCompletedTasks() {
        return completedTasks;
    }
    
    public void setCompletedTasks(Integer completedTasks) {
        this.completedTasks = completedTasks;
    }
    
    public Double getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(Double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public List<TodoResponse> getTodos() {
        return todos;
    }
    
    public void setTodos(List<TodoResponse> todos) {
        this.todos = todos;
    }
}