package com.devflow.presentation.controllers;

import com.devflow.application.dto.request.task.CreateTaskRequest;
import com.devflow.application.dto.request.task.UpdateTaskRequest;
import com.devflow.application.dto.response.task.KanbanBoardResponse;
import com.devflow.application.dto.response.task.TaskResponse;
import com.devflow.domain.enums.TaskStatus;
import com.devflow.domain.services.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    /**
     * POST /api/tasks
     * Créer une nouvelle tâche
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/tasks
     * Récupérer toutes les tâches de l'utilisateur connecté
     * Supporte le filtrage par statut : ?status=TODO
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(
            @RequestParam(required = false) TaskStatus status) {

        if (status != null) {
            // Filtrer par statut si fourni
            List<TaskResponse> tasks = taskService.getTasksByStatus(status);
            return ResponseEntity.ok(tasks);
        } else {
            // Sinon retourner toutes les tâches
            List<TaskResponse> tasks = taskService.getAllTasks();
            return ResponseEntity.ok(tasks);
        }
    }

    /**
     * GET /api/tasks/kanban
     * Récupérer les tâches organisées en board Kanban (3 colonnes)
     */
    @GetMapping("/kanban")
    public ResponseEntity<KanbanBoardResponse> getKanbanBoard() {
        KanbanBoardResponse kanban = taskService.getKanbanBoard();
        return ResponseEntity.ok(kanban);
    }

    /**
     * GET /api/tasks/{id}
     * Récupérer une tâche par son ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * PUT /api/tasks/{id}
     * Mettre à jour une tâche complète
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request) {

        TaskResponse updatedTask = taskService.updateTask(id, request);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * PATCH /api/tasks/{id}/status
     * Changer seulement le statut d'une tâche (pour drag & drop)
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponse> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        // Récupérer le nouveau statut depuis le body
        String statusStr = body.get("status");
        if (statusStr == null) {
            return ResponseEntity.badRequest().build();
        }

        TaskStatus newStatus = TaskStatus.valueOf(statusStr);
        TaskResponse updatedTask = taskService.updateTaskStatus(id, newStatus);

        return ResponseEntity.ok(updatedTask);
    }

    /**
     * DELETE /api/tasks/{id}
     * Supprimer une tâche
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}