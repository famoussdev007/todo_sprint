package com.todo.list.repository;

import com.todo.list.model.Todo;
import com.todo.list.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByCreatorOrderByCreatedAtDesc(User creator);
    List<Todo> findByCreatorAndCompletedOrderByCreatedAtDesc(User creator, Boolean completed);
}
