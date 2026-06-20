package com.todo.list.controller;

import com.todo.list.dto.TodoRequest;
import com.todo.list.model.Todo;
import com.todo.list.model.User;
import com.todo.list.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/// Contrôleur REST pour les opérations sur les tâches protégeant les endpoints via JWT
@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TodoController {

    private final TodoService todoService;

    // GET /api/todos ou /api/todos?completed=true|false
    @GetMapping
    public ResponseEntity<List<Todo>> getAll(
            @AuthenticationPrincipal User user,
            @RequestParam(required = false) Boolean completed) {
        if (completed != null) {
            return ResponseEntity.ok(todoService.getByStatus(user, completed));
        }
        return ResponseEntity.ok(todoService.getAll(user));
    }

    // GET /api/todos/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Todo> getById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(todoService.getById(user, id));
    }

    // POST /api/todos
    @PostMapping
    public ResponseEntity<Todo> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody TodoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todoService.create(user, request));
    }

    // PUT /api/todos/{id}
    @PutMapping("/{id}")
    public ResponseEntity<Todo> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest request) {
        return ResponseEntity.ok(todoService.update(user, id, request));
    }

    // PATCH /api/todos/{id}/toggle
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<Todo> toggle(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        return ResponseEntity.ok(todoService.toggle(user, id));
    }

    // DELETE /api/todos/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        todoService.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
