package com.aitodolist.repository;

import com.aitodolist.entity.TodoList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TodoListRepository extends JpaRepository<TodoList, Long> {
    List<TodoList> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    Optional<TodoList> findByIdAndUserId(Long id, Long userId);
    
    List<TodoList> findByUserId(Long userId);
    
    long countByUserId(Long userId);
}