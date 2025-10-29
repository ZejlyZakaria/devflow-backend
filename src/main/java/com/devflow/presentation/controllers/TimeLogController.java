package com.devflow.presentation.controllers;

import com.devflow.application.dto.request.timelog.StartTimerRequest;
import com.devflow.application.dto.response.timelog.TimeLogResponse;
import com.devflow.domain.services.TimeLogService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timelogs")
public class TimeLogController {

    @Autowired
    private TimeLogService timeLogService;

    /**
     * POST /api/timelogs/start
     * Démarrer un timer
     */
    @PostMapping("/start")
    public ResponseEntity<TimeLogResponse> startTimer(@Valid @RequestBody StartTimerRequest request) {
        TimeLogResponse response = timeLogService.startTimer(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * POST /api/timelogs/{id}/stop
     * Arrêter un timer
     */
    @PostMapping("/{id}/stop")
    public ResponseEntity<TimeLogResponse> stopTimer(@PathVariable Long id) {
        TimeLogResponse response = timeLogService.stopTimer(id);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/timelogs/active
     * Récupérer le timer actif (s'il existe)
     */
    @GetMapping("/active")
    public ResponseEntity<TimeLogResponse> getActiveTimer() {
        TimeLogResponse active = timeLogService.getActiveTimer();
        if (active == null) {
            return ResponseEntity.noContent().build();  // 204 No Content
        }
        return ResponseEntity.ok(active);
    }

    /**
     * GET /api/timelogs/task/{taskId}
     * Récupérer tous les TimeLogs d'une tâche
     */
    @GetMapping("/task/{taskId}")
    public ResponseEntity<List<TimeLogResponse>> getTimeLogsByTask(@PathVariable Long taskId) {
        List<TimeLogResponse> logs = timeLogService.getTimeLogsByTask(taskId);
        return ResponseEntity.ok(logs);
    }

    /**
     * GET /api/timelogs
     * Récupérer tous les TimeLogs de l'utilisateur connecté
     */
    @GetMapping
    public ResponseEntity<List<TimeLogResponse>> getAllTimeLogs() {
        List<TimeLogResponse> logs = timeLogService.getAllTimeLogs();
        return ResponseEntity.ok(logs);
    }
}