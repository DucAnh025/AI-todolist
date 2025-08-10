package com.aitodolist.service;

import com.aitodolist.dto.request.CreateAiTodoListRequest;
import com.aitodolist.dto.response.TodoListResponse;
import com.aitodolist.dto.response.TodoResponse;
import com.aitodolist.entity.*;
import com.aitodolist.repository.TodoListRepository;
import com.aitodolist.repository.TodoRepository;
import com.aitodolist.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TodoListService {
    
    @Autowired
    private TodoListRepository todoListRepository;
    
    @Autowired
    private TodoRepository todoRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AiService aiService;
    
    public List<TodoListResponse> getAllTodoListsByUserId(Long userId) {
        List<TodoList> todoLists = todoListRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return todoLists.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public Optional<TodoListResponse> getTodoListById(Long id, Long userId) {
        Optional<TodoList> todoList = todoListRepository.findByIdAndUserId(id, userId);
        return todoList.map(this::convertToResponseWithTodos);
    }
    
    public TodoListResponse createAiTodoList(CreateAiTodoListRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Create the TodoList entity
        TodoList todoList = new TodoList();
        todoList.setTitle(generateTitleFromGoal(request.getGoal()));
        todoList.setGoal(request.getGoal());
        todoList.setTotalDays(request.getTotalDays());
        todoList.setTaskDuration(request.getTaskDuration());
        todoList.setUser(user);
        todoList.setCreatedAt(LocalDateTime.now());
        todoList.setUpdatedAt(LocalDateTime.now());
        
        // Save the TodoList first to get an ID
        TodoList savedTodoList = todoListRepository.save(todoList);
        
        // Generate tasks using AI
        List<Todo> generatedTodos = aiService.generateTodos(request, savedTodoList, user);
        
        // Save all generated todos
        todoRepository.saveAll(generatedTodos);
        
        // Update total tasks count
        savedTodoList.setTotalTasks(generatedTodos.size());
        savedTodoList = todoListRepository.save(savedTodoList);
        
        return convertToResponseWithTodos(savedTodoList);
    }
    
    public boolean deleteTodoList(Long id, Long userId) {
        Optional<TodoList> todoList = todoListRepository.findByIdAndUserId(id, userId);
        if (todoList.isPresent()) {
            todoListRepository.delete(todoList.get());
            return true;
        }
        return false;
    }
    
    public List<TodoResponse> getTodosByDay(Long todoListId, Integer dayNumber, Long userId) {
        // Verify user owns this todo list
        Optional<TodoList> todoList = todoListRepository.findByIdAndUserId(todoListId, userId);
        if (todoList.isEmpty()) {
            throw new RuntimeException("Todo list not found or access denied");
        }
        
        List<Todo> todos = todoRepository.findByTodoListIdAndDayNumberOrderByOrderInDayAsc(todoListId, dayNumber);
        return todos.stream()
                .map(this::convertTodoToResponse)
                .collect(Collectors.toList());
    }
    
    public void updateTodoListProgress(Long todoListId) {
        Optional<TodoList> todoListOpt = todoListRepository.findById(todoListId);
        if (todoListOpt.isPresent()) {
            TodoList todoList = todoListOpt.get();
            long completedCount = todoRepository.countByTodoListIdAndStatus(todoListId, TodoStatus.COMPLETED);
            todoList.setCompletedTasks((int) completedCount);
            todoList.setUpdatedAt(LocalDateTime.now());
            todoListRepository.save(todoList);
        }
    }
    
    private TodoListResponse convertToResponse(TodoList todoList) {
        return new TodoListResponse(
                todoList.getId(),
                todoList.getTitle(),
                todoList.getGoal(),
                todoList.getTotalDays(),
                todoList.getTaskDuration(),
                todoList.getTotalTasks(),
                todoList.getCompletedTasks(),
                todoList.getCompletionPercentage(),
                todoList.getCreatedAt(),
                todoList.getUpdatedAt(),
                todoList.getUser().getId()
        );
    }
    
    private TodoListResponse convertToResponseWithTodos(TodoList todoList) {
        TodoListResponse response = convertToResponse(todoList);
        
        // Get all todos for this list
        List<Todo> todos = todoRepository.findByTodoListIdOrderByDayNumberAscOrderInDayAsc(todoList.getId());
        List<TodoResponse> todoResponses = todos.stream()
                .map(this::convertTodoToResponse)
                .collect(Collectors.toList());
        
        response.setTodos(todoResponses);
        return response;
    }
    
    private TodoResponse convertTodoToResponse(Todo todo) {
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.getPriority(),
                todo.getStatus(),
                todo.getCreatedAt(),
                todo.getUpdatedAt(),
                todo.getUser().getId(),
                todo.getTodoList() != null ? todo.getTodoList().getId() : null,
                todo.getDayNumber(),
                todo.getOrderInDay(),
                todo.getEstimatedDuration()
        );
    }
    
    private String generateTitleFromGoal(String goal) {
        // Simple title generation - in production, this could be more sophisticated
        if (goal.length() > 50) {
            return goal.substring(0, 47) + "...";
        }
        return goal;
    }
}