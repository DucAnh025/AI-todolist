package com.aitodolist.controller;

import com.aitodolist.dto.request.CreateAiTodoListRequest;
import com.aitodolist.dto.response.TodoListResponse;
import com.aitodolist.dto.response.TodoResponse;
import com.aitodolist.service.TodoListService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/todo-lists")
@CrossOrigin(origins = "*")
public class TodoListController {
    
    @Autowired
    private TodoListService todoListService;
    
    @GetMapping
    public ResponseEntity<List<TodoListResponse>> getAllTodoLists(@RequestParam Long userId) {
        List<TodoListResponse> todoLists = todoListService.getAllTodoListsByUserId(userId);
        return ResponseEntity.ok(todoLists);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TodoListResponse> getTodoListById(@PathVariable Long id, @RequestParam Long userId) {
        Optional<TodoListResponse> todoList = todoListService.getTodoListById(id, userId);
        return todoList.map(ResponseEntity::ok)
                      .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/ai-generate")
    public ResponseEntity<TodoListResponse> createAiTodoList(@Valid @RequestBody CreateAiTodoListRequest request,
                                                            @RequestParam Long userId) {
        try {
            TodoListResponse createdTodoList = todoListService.createAiTodoList(request, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdTodoList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodoList(@PathVariable Long id, @RequestParam Long userId) {
        boolean deleted = todoListService.deleteTodoList(id, userId);
        return deleted ? ResponseEntity.noContent().build() 
                      : ResponseEntity.notFound().build();
    }
    
    @GetMapping("/{todoListId}/days/{dayNumber}/todos")
    public ResponseEntity<List<TodoResponse>> getTodosByDay(@PathVariable Long todoListId,
                                                           @PathVariable Integer dayNumber,
                                                           @RequestParam Long userId) {
        try {
            List<TodoResponse> todos = todoListService.getTodosByDay(todoListId, dayNumber, userId);
            return ResponseEntity.ok(todos);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}