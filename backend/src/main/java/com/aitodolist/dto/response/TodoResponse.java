package com.aitodolist.dto.response;

import com.aitodolist.entity.Priority;
import com.aitodolist.entity.TodoStatus;
import java.time.LocalDateTime;

public class TodoResponse {
    private Long id;
    private String title;
    private String description;
    private Priority priority;
    private TodoStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long userId;
    
    // New fields for AI-generated todos
    private Long todoListId;
    private Integer dayNumber;
    private Integer orderInDay;
    private Integer estimatedDuration;
    
    // Constructors
    public TodoResponse() {}
    
    public TodoResponse(Long id, String title, String description, Priority priority, 
                       TodoStatus status, LocalDateTime createdAt, LocalDateTime updatedAt, Long userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.userId = userId;
    }
    
    // Full constructor with new fields
    public TodoResponse(Long id, String title, String description, Priority priority, 
                       TodoStatus status, LocalDateTime createdAt, LocalDateTime updatedAt, 
                       Long userId, Long todoListId, Integer dayNumber, Integer orderInDay, 
                       Integer estimatedDuration) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.userId = userId;
        this.todoListId = todoListId;
        this.dayNumber = dayNumber;
        this.orderInDay = orderInDay;
        this.estimatedDuration = estimatedDuration;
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
    
    public Long getTodoListId() {
        return todoListId;
    }
    
    public void setTodoListId(Long todoListId) {
        this.todoListId = todoListId;
    }
    
    public Integer getDayNumber() {
        return dayNumber;
    }
    
    public void setDayNumber(Integer dayNumber) {
        this.dayNumber = dayNumber;
    }
    
    public Integer getOrderInDay() {
        return orderInDay;
    }
    
    public void setOrderInDay(Integer orderInDay) {
        this.orderInDay = orderInDay;
    }
    
    public Integer getEstimatedDuration() {
        return estimatedDuration;
    }
    
    public void setEstimatedDuration(Integer estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }
}