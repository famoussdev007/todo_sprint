package com.todo.list.service;

import com.todo.list.dto.TodoRequest;
import com.todo.list.model.Todo;
import com.todo.list.model.User;
import com.todo.list.repository.TodoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/// Service métier gérant les opérations sur les tâches avec contrôle d'accès basé sur le créateur
@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {

    private final TodoRepository todoRepository;

    /// Récupère toutes les tâches créées par l'utilisateur connecté
    public List<Todo> getAll(User user) {
        return todoRepository.findByCreatorOrderByCreatedAtDesc(user);
    }

    /// Filtre les tâches de l'utilisateur par statut complété
    public List<Todo> getByStatus(User user, Boolean completed) {
        return todoRepository.findByCreatorAndCompletedOrderByCreatedAtDesc(user, completed);
    }

    /// Récupère une tâche par ID en vérifiant que l'utilisateur connecté en est le créateur
    public Todo getById(User user, Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tâche introuvable avec l'id: " + id));
        
        // Validation des droits d'accès
        if (!todo.getCreator().getId().equals(user.getId())) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à accéder à cette tâche");
        }
        return todo;
    }

    /// Crée une tâche et la lie à son auteur (l'utilisateur connecté)
    public Todo create(User user, TodoRequest request) {
        Todo todo = Todo.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : Todo.Priority.MEDIUM)
                .completed(false)
                .creator(user)
                .build();
        return todoRepository.save(todo);
    }

    /// Met à jour les détails d'une tâche
    public Todo update(User user, Long id, TodoRequest request) {
        Todo todo = getById(user, id);
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        if (request.getPriority() != null) {
            todo.setPriority(request.getPriority());
        }
        return todoRepository.save(todo);
    }

    /// Bascule l'état complété/non-complété
    public Todo toggle(User user, Long id) {
        Todo todo = getById(user, id);
        todo.setCompleted(!todo.getCompleted());
        return todoRepository.save(todo);
    }

    /// Supprime la tâche (Seul le créateur original peut supprimer une tâche)
    public void delete(User user, Long id) {
        Todo todo = getById(user, id);
        if (!todo.getCreator().getId().equals(user.getId())) {
            throw new AccessDeniedException("Seul le créateur peut supprimer cette tâche");
        }
        todoRepository.delete(todo);
    }
}
