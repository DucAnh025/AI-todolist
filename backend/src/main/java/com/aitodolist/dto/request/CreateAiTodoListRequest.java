package com.aitodolist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

public class CreateAiTodoListRequest {
    
    @NotBlank(message = "Goal is required")
    private String goal;
    
    @NotNull(message = "Total days is required")
    @Min(value = 1, message = "Total days must be at least 1")
    @Max(value = 365, message = "Total days cannot exceed 365")
    private Integer totalDays;
    
    @NotNull(message = "Task duration is required")
    @Min(value = 15, message = "Task duration must be at least 15 minutes")
    @Max(value = 480, message = "Task duration cannot exceed 8 hours")
    private Integer taskDuration; // in minutes
    
    // Constructors
    public CreateAiTodoListRequest() {}
    
    public CreateAiTodoListRequest(String goal, Integer totalDays, Integer taskDuration) {
        this.goal = goal;
        this.totalDays = totalDays;
        this.taskDuration = taskDuration;
    }
    
    // Getters and Setters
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
}