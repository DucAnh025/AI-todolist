package com.aitodolist.service;

import com.aitodolist.dto.request.CreateTodoRequest;
import com.aitodolist.dto.request.UpdateTodoRequest;
import com.aitodolist.dto.response.TodoResponse;
import com.aitodolist.entity.Todo;
import com.aitodolist.entity.TodoStatus;
import com.aitodolist.entity.User;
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
public class TodoService {
    
    @Autowired
    private TodoRepository todoRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TodoListService todoListService;
    
    public List<TodoResponse> getAllTodosByUserId(Long userId) {
        List<Todo> todos = todoRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return todos.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    public Optional<TodoResponse> getTodoById(Long id, Long userId) {
        Optional<Todo> todo = todoRepository.findByIdAndUserId(id, userId);
        return todo.map(this::convertToResponse);
    }
    
    public TodoResponse createTodo(CreateTodoRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setPriority(request.getPriority());
        todo.setStatus(TodoStatus.PENDING);
        todo.setUser(user);
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        
        Todo savedTodo = todoRepository.save(todo);
        return convertToResponse(savedTodo);
    }
    
    public Optional<TodoResponse> updateTodo(Long id, UpdateTodoRequest request, Long userId) {
        Optional<Todo> todoOpt = todoRepository.findByIdAndUserId(id, userId);
        
        if (todoOpt.isPresent()) {
            Todo todo = todoOpt.get();
            TodoStatus oldStatus = todo.getStatus();
            
            if (request.getTitle() != null) {
                todo.setTitle(request.getTitle());
            }
            if (request.getDescription() != null) {
                todo.setDescription(request.getDescription());
            }
            if (request.getPriority() != null) {
                todo.setPriority(request.getPriority());
            }
            if (request.getStatus() != null) {
                todo.setStatus(request.getStatus());
            }
            
            todo.setUpdatedAt(LocalDateTime.now());
            
            Todo updatedTodo = todoRepository.save(todo);
            
            // Update TodoList progress if status changed and todo belongs to a list
            if (todo.getTodoList() != null && !oldStatus.equals(todo.getStatus())) {
                todoListService.updateTodoListProgress(todo.getTodoList().getId());
            }
            
            return Optional.of(convertToResponse(updatedTodo));
        }
        
        return Optional.empty();
    }
    
    public boolean deleteTodo(Long id, Long userId) {
        Optional<Todo> todo = todoRepository.findByIdAndUserId(id, userId);
        if (todo.isPresent()) {
            Todo todoEntity = todo.get();
            Long todoListId = todoEntity.getTodoList() != null ? todoEntity.getTodoList().getId() : null;
            
            todoRepository.delete(todoEntity);
            
            // Update TodoList progress if todo belonged to a list
            if (todoListId != null) {
                todoListService.updateTodoListProgress(todoListId);
            }
            
            return true;
        }
        return false;
    }
    
    public List<TodoResponse> getTodosByStatus(TodoStatus status, Long userId) {
        List<Todo> todos = todoRepository.findByStatusAndUserIdOrderByCreatedAtDesc(status, userId);
        return todos.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }
    
    private TodoResponse convertToResponse(Todo todo) {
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
}