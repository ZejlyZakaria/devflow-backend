package com.devflow.application.dto.response.task;

import com.devflow.domain.enums.Priority;
import com.devflow.domain.enums.TaskStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {

    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private Priority priority;

    private Integer estimatedMinutes;
    private Integer actualMinutes;  // Calculé depuis les TimeLogs

    private String githubBranch;
    private String githubRepo;

    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private Long userId;  // ID du propriétaire
}