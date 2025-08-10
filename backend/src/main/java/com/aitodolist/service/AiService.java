package com.aitodolist.service;

import com.aitodolist.dto.request.CreateAiTodoListRequest;
import com.aitodolist.entity.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${gemini.api.key:}")
    private String geminiApiKey;
    
    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent}")
    private String geminiApiUrl;
    
    public AiService() {
        this.webClient = WebClient.builder().build();
        this.objectMapper = new ObjectMapper();
    }
    
    public List<Todo> generateTodos(CreateAiTodoListRequest request, TodoList todoList, User user) {
        if (geminiApiKey == null || geminiApiKey.isEmpty()) {
            // Fallback to mock data if no API key is configured
            return generateMockTodos(request, todoList, user);
        }
        
        try {
            String prompt = buildPrompt(request);
            String aiResponse = callGeminiApi(prompt);
            return parseTodosFromAiResponse(aiResponse, request, todoList, user);
        } catch (Exception e) {
            // Fallback to mock data if AI call fails
            System.err.println("AI service failed, using fallback: " + e.getMessage());
            return generateMockTodos(request, todoList, user);
        }
    }
    
    private String buildPrompt(CreateAiTodoListRequest request) {
        return String.format(
            "Create a detailed learning plan for the goal: \"%s\"\n" +
            "Requirements:\n" +
            "- Total duration: %d days\n" +
            "- Each task should take approximately %d minutes\n" +
            "- Break down the goal into small, actionable tasks\n" +
            "- Distribute tasks evenly across the %d days\n" +
            "- Each task should be specific and measurable\n" +
            "- Return the response as a JSON array with this exact format:\n" +
            "[\n" +
            "  {\n" +
            "    \"day\": 1,\n" +
            "    \"order\": 1,\n" +
            "    \"title\": \"Task title\",\n" +
            "    \"description\": \"Detailed description\",\n" +
            "    \"duration\": %d\n" +
            "  }\n" +
            "]\n" +
            "Important: Return ONLY the JSON array, no additional text or formatting.",
            request.getGoal(), 
            request.getTotalDays(),
            request.getTaskDuration(),
            request.getTotalDays(),
            request.getTaskDuration()
        );
    }
    
    private String callGeminiApi(String prompt) {
        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(
                    Map.of("text", prompt)
                ))
            )
        );
        
        String response = webClient.post()
            .uri(geminiApiUrl + "?key=" + geminiApiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String.class)
            .block();
            
        return extractTextFromGeminiResponse(response);
    }
    
    private String extractTextFromGeminiResponse(String response) {
        try {
            JsonNode jsonNode = objectMapper.readTree(response);
            JsonNode candidates = jsonNode.get("candidates");
            if (candidates != null && candidates.size() > 0) {
                JsonNode content = candidates.get(0).get("content");
                if (content != null) {
                    JsonNode parts = content.get("parts");
                    if (parts != null && parts.size() > 0) {
                        JsonNode text = parts.get(0).get("text");
                        if (text != null) {
                            return text.asText();
                        }
                    }
                }
            }
            throw new RuntimeException("Invalid response format from Gemini API");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse Gemini API response", e);
        }
    }
    
    private List<Todo> parseTodosFromAiResponse(String aiResponse, CreateAiTodoListRequest request, 
                                               TodoList todoList, User user) {
        try {
            // Clean the response to extract JSON
            String jsonStr = aiResponse.trim();
            if (jsonStr.startsWith("```json")) {
                jsonStr = jsonStr.substring(7);
            }
            if (jsonStr.endsWith("```")) {
                jsonStr = jsonStr.substring(0, jsonStr.length() - 3);
            }
            jsonStr = jsonStr.trim();
            
            JsonNode tasksArray = objectMapper.readTree(jsonStr);
            List<Todo> todos = new ArrayList<>();
            
            for (JsonNode taskNode : tasksArray) {
                Todo todo = new Todo();
                todo.setTitle(taskNode.get("title").asText());
                todo.setDescription(taskNode.get("description").asText());
                todo.setDayNumber(taskNode.get("day").asInt());
                todo.setOrderInDay(taskNode.get("order").asInt());
                todo.setEstimatedDuration(taskNode.get("duration").asInt());
                todo.setPriority(Priority.MEDIUM);
                todo.setStatus(TodoStatus.PENDING);
                todo.setTodoList(todoList);
                todo.setUser(user);
                todo.setCreatedAt(LocalDateTime.now());
                todo.setUpdatedAt(LocalDateTime.now());
                
                todos.add(todo);
            }
            
            return todos;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse AI response", e);
        }
    }
    
    private List<Todo> generateMockTodos(CreateAiTodoListRequest request, TodoList todoList, User user) {
        List<Todo> todos = new ArrayList<>();
        
        // Calculate tasks per day
        int tasksPerDay = calculateTasksPerDay(request.getTaskDuration());
        int totalTasks = request.getTotalDays() * tasksPerDay;
        
        String baseGoal = request.getGoal().toLowerCase();
        
        for (int day = 1; day <= request.getTotalDays(); day++) {
            for (int order = 1; order <= tasksPerDay; order++) {
                Todo todo = new Todo();
                todo.setTitle(generateMockTaskTitle(baseGoal, day, order));
                todo.setDescription(generateMockTaskDescription(baseGoal, day, order));
                todo.setDayNumber(day);
                todo.setOrderInDay(order);
                todo.setEstimatedDuration(request.getTaskDuration());
                todo.setPriority(Priority.MEDIUM);
                todo.setStatus(TodoStatus.PENDING);
                todo.setTodoList(todoList);
                todo.setUser(user);
                todo.setCreatedAt(LocalDateTime.now());
                todo.setUpdatedAt(LocalDateTime.now());
                
                todos.add(todo);
            }
        }
        
        return todos;
    }
    
    private int calculateTasksPerDay(int taskDuration) {
        // Assume 2-4 hours of productive time per day (120-240 minutes)
        int productiveMinutesPerDay = 180; // 3 hours average
        return Math.max(1, productiveMinutesPerDay / taskDuration);
    }
    
    private String generateMockTaskTitle(String goal, int day, int order) {
        if (goal.contains("react") || goal.contains("javascript")) {
            String[] reactTasks = {
                "Setup development environment", "Learn JSX basics", "Create first component",
                "Handle events and state", "Work with props", "Use React hooks",
                "Build a simple app", "Style with CSS", "Handle forms",
                "Practice debugging", "Build project", "Deploy application"
            };
            int index = ((day - 1) * 3 + (order - 1)) % reactTasks.length;
            return reactTasks[index];
        } else if (goal.contains("travel") || goal.contains("trip")) {
            String[] travelTasks = {
                "Research destination", "Check visa requirements", "Book flights",
                "Find accommodation", "Plan itinerary", "Pack essentials",
                "Confirm bookings", "Get travel insurance", "Exchange currency",
                "Download offline maps", "Final preparations", "Enjoy the trip!"
            };
            int index = ((day - 1) * 3 + (order - 1)) % travelTasks.length;
            return travelTasks[index];
        } else {
            return String.format("Task %d for Day %d", order, day);
        }
    }
    
    private String generateMockTaskDescription(String goal, int day, int order) {
        return String.format("Complete this task as part of your goal: %s. This is day %d, task %d.", 
                           goal, day, order);
    }
}