package com.devflow.domain.services;

import com.devflow.application.dto.request.timelog.StartTimerRequest;
import com.devflow.application.dto.response.timelog.TimeLogResponse;
import com.devflow.application.mappers.TimeLogMapper;
import com.devflow.domain.entities.Task;
import com.devflow.domain.entities.TimeLog;
import com.devflow.domain.entities.User;
import com.devflow.infrastructure.repositories.TaskRepository;
import com.devflow.infrastructure.repositories.TimeLogRepository;
import com.devflow.infrastructure.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TimeLogService {

    @Autowired
    private TimeLogRepository timeLogRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TimeLogMapper timeLogMapper;

    /**
     * Récupère l'utilisateur connecté
     */
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Démarrer un timer sur une tâche
     */
    public TimeLogResponse startTimer(StartTimerRequest request) {
        User currentUser = getCurrentUser();

        // Charger la tâche
        Task task = taskRepository.findById(request.getTaskId())
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // Vérifier que la tâche appartient à l'utilisateur
        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission to track time on this task");
        }

        // Vérifier s'il y a déjà un timer actif pour cet utilisateur
        List<TimeLog> activeLogs = timeLogRepository.findByUserIdAndEndTimeIsNull(currentUser.getId());
        if (!activeLogs.isEmpty()) {
            throw new RuntimeException("You already have an active timer. Stop it first.");
        }

        // Créer un nouveau TimeLog
        TimeLog timeLog = new TimeLog();
        timeLog.setTask(task);
        timeLog.setUser(currentUser);
        timeLog.setStartTime(LocalDateTime.now());
        timeLog.setNote(request.getNote());
        timeLog.setCreatedAt(LocalDateTime.now());

        TimeLog savedLog = timeLogRepository.save(timeLog);

        return timeLogMapper.toResponse(savedLog);
    }

    /**
     * Arrêter le timer actif
     */
    public TimeLogResponse stopTimer(Long timeLogId) {
        User currentUser = getCurrentUser();

        TimeLog timeLog = timeLogRepository.findById(timeLogId)
                .orElseThrow(() -> new RuntimeException("TimeLog not found"));

        // Vérifier propriété
        if (!timeLog.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission");
        }

        // Vérifier que le timer est actif
        if (timeLog.getEndTime() != null) {
            throw new RuntimeException("Timer is already stopped");
        }

        // Arrêter le timer
        LocalDateTime endTime = LocalDateTime.now();
        timeLog.setEndTime(endTime);

        // Calculer la durée en minutes
        Duration duration = Duration.between(timeLog.getStartTime(), endTime);
        int minutes = (int) duration.toMinutes();
        timeLog.setDurationMinutes(minutes);

        TimeLog updatedLog = timeLogRepository.save(timeLog);

        // Mettre à jour actualMinutes de la Task
        Task task = timeLog.getTask();
        Integer currentActual = task.getActualMinutes() != null ? task.getActualMinutes() : 0;
        task.setActualMinutes(currentActual + minutes);
        taskRepository.save(task);

        return timeLogMapper.toResponse(updatedLog);
    }

    /**
     * Récupérer le timer actif (s'il existe)
     */
    public TimeLogResponse getActiveTimer() {
        User currentUser = getCurrentUser();

        List<TimeLog> activeLogs = timeLogRepository.findByUserIdAndEndTimeIsNull(currentUser.getId());

        if (activeLogs.isEmpty()) {
            return null;  // Pas de timer actif
        }

        return timeLogMapper.toResponse(activeLogs.get(0));
    }

    /**
     * Récupérer tous les TimeLogs d'une tâche
     */
    public List<TimeLogResponse> getTimeLogsByTask(Long taskId) {
        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission");
        }

        List<TimeLog> logs = timeLogRepository.findByTaskIdOrderByStartTimeDesc(taskId);

        return logs.stream()
                .map(timeLogMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer tous les TimeLogs de l'utilisateur
     */
    public List<TimeLogResponse> getAllTimeLogs() {
        User currentUser = getCurrentUser();

        List<TimeLog> logs = timeLogRepository.findByUserIdOrderByStartTimeDesc(currentUser.getId());

        return logs.stream()
                .map(timeLogMapper::toResponse)
                .collect(Collectors.toList());
    }
}