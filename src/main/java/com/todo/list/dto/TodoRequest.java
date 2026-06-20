package com.todo.list.dto;

import com.todo.list.model.Todo;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TodoRequest {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    private String description;

    private Todo.Priority priority = Todo.Priority.MEDIUM;
}
