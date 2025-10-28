package com.devflow.application.dto.request.task;

import com.devflow.domain.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateTaskRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must be less than 2000 characters")
    private String description;

    private Priority priority = Priority.MEDIUM;  // Par défaut MEDIUM

    private Integer estimatedMinutes;  // Temps estimé (optionnel)

    private LocalDateTime dueDate;  // Date limite (optionnel)

    private String githubBranch;  // Branche Git liée (optionnel)

    private String githubRepo;  // Repo Git lié (optionnel)
}