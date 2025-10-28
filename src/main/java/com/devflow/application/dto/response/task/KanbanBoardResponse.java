package com.devflow.application.dto.response.task;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class KanbanBoardResponse {

    private List<TaskResponse> todo;
    private List<TaskResponse> inProgress;
    private List<TaskResponse> done;

    // Stats optionnelles
    private Integer totalTasks;
    private Integer completedTasks;
    private Integer inProgressTasks;
}