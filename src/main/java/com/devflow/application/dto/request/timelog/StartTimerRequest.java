package com.devflow.application.dto.request.timelog;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StartTimerRequest {

    @NotNull(message = "Task ID is required")
    private Long taskId;

    private String note;  // Note optionnelle (ex: "Working on API endpoints")
}