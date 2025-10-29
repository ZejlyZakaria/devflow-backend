package com.devflow.application.mappers;

import com.devflow.application.dto.response.timelog.TimeLogResponse;
import com.devflow.domain.entities.TimeLog;
import org.springframework.stereotype.Component;

@Component
public class TimeLogMapper {

    /**
     * Convertit TimeLog → TimeLogResponse
     */
    public TimeLogResponse toResponse(TimeLog timeLog) {
        if (timeLog == null) {
            return null;
        }

        TimeLogResponse response = new TimeLogResponse();
        response.setId(timeLog.getId());
        response.setTaskId(timeLog.getTask().getId());
        response.setTaskTitle(timeLog.getTask().getTitle());  // Pour affichage
        response.setStartTime(timeLog.getStartTime());
        response.setEndTime(timeLog.getEndTime());
        response.setDurationMinutes(timeLog.getDurationMinutes());
        response.setNote(timeLog.getNote());
        response.setCreatedAt(timeLog.getCreatedAt());

        return response;
    }
}