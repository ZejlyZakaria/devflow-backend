package com.devflow.application.dto.request.task;

import com.devflow.domain.enums.Priority;
import com.devflow.domain.enums.TaskStatus;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateTaskRequest {

    @Size(max = 255, message = "Title must be less than 255 characters")
    private String title;

    @Size(max = 2000, message = "Description must be less than 2000 characters")
    private String description;

    private TaskStatus status;

    private Priority priority;

    private Integer estimatedMinutes;

    private LocalDateTime dueDate;

    private String githubBranch;

    private String githubRepo;
}