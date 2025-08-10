package com.aitodolist.repository;

import com.aitodolist.entity.Todo;
import com.aitodolist.entity.TodoStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Todo> findByIdAndUserId(Long id, Long userId);

    List<Todo> findByStatusAndUserIdOrderByCreatedAtDesc(TodoStatus status, Long userId);

    List<Todo> findByUserId(Long userId);
    
    // New methods for AI-generated todo lists
    List<Todo> findByTodoListIdOrderByDayNumberAscOrderInDayAsc(Long todoListId);
    
    List<Todo> findByTodoListIdAndDayNumberOrderByOrderInDayAsc(Long todoListId, Integer dayNumber);
    
    List<Todo> findByTodoListIdAndStatusOrderByDayNumberAscOrderInDayAsc(Long todoListId, TodoStatus status);
    
    long countByTodoListIdAndStatus(Long todoListId, TodoStatus status);
}