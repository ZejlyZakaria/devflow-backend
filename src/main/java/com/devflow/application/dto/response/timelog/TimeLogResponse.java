package com.devflow.application.dto.response.timelog;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TimeLogResponse {

    private Long id;
    private Long taskId;
    private String taskTitle;  // Pour afficher le titre de la tâche

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer durationMinutes;

    private String note;
    private LocalDateTime createdAt;
}