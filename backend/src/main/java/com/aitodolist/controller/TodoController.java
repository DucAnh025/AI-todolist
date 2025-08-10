package com.aitodolist.controller;

import com.aitodolist.dto.request.CreateTodoRequest;
import com.aitodolist.dto.request.UpdateTodoRequest;
import com.aitodolist.dto.response.TodoResponse;
import com.aitodolist.entity.TodoStatus;
import com.aitodolist.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoController {
    
    @Autowired
    private TodoService todoService;
    
    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos(@RequestParam Long userId) {
        List<TodoResponse> todos = todoService.getAllTodosByUserId(userId);
        return ResponseEntity.ok(todos);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id, @RequestParam Long userId) {
        Optional<TodoResponse> todo = todoService.getTodoById(id, userId);
        return todo.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(@Valid @RequestBody CreateTodoRequest request, 
                                                  @RequestParam Long userId) {
        try {
            TodoResponse createdTodo = todoService.createTodo(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTodo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(@PathVariable Long id, 
                                                  @Valid @RequestBody UpdateTodoRequest request,
                                                  @RequestParam Long userId) {
        Optional<TodoResponse> updatedTodo = todoService.updateTodo(id, request, userId);
        return updatedTodo.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id, @RequestParam Long userId) {
        boolean deleted = todoService.deleteTodo(id, userId);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TodoResponse>> getTodosByStatus(@PathVariable TodoStatus status, 
                                                              @RequestParam Long userId) {
        List<TodoResponse> todos = todoService.getTodosByStatus(status, userId);
        return ResponseEntity.ok(todos);
    }
}