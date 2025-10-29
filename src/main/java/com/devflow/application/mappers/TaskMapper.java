package com.devflow.application.mappers;

import com.devflow.application.dto.request.task.CreateTaskRequest;
import com.devflow.application.dto.request.task.UpdateTaskRequest;
import com.devflow.application.dto.response.task.TaskResponse;
import com.devflow.domain.entities.Task;
import com.devflow.domain.entities.User;
import com.devflow.domain.enums.TaskStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class TaskMapper {

    /**
     * Convertit une entité Task en TaskResponse (pour l'API)
     */
    public TaskResponse toResponse(Task task) {
        if (task == null) {
            return null;
        }

        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());

        response.setEstimatedMinutes(task.getEstimatedMinutes());
        response.setActualMinutes(task.getActualMinutes());

        response.setGithubBranch(task.getGithubBranch());
        response.setGithubRepo(task.getGithubRepo());

        response.setDueDate(task.getDueDate());
        response.setCompletedAt(task.getCompletedAt());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());

        // Important : on met juste l'ID du user, pas tout l'objet
        if (task.getUser() != null) {
            response.setUserId(task.getUser().getId());
        }

        return response;
    }

    /**
     * Convertit un CreateTaskRequest en entité Task
     */
    public Task toEntity(CreateTaskRequest request, User user) {
        if (request == null) {
            return null;
        }

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setEstimatedMinutes(request.getEstimatedMinutes());
        task.setDueDate(request.getDueDate());
        task.setGithubBranch(request.getGithubBranch());
        task.setGithubRepo(request.getGithubRepo());

        // Valeurs par défaut
        task.setUser(user);
        task.setStatus(TaskStatus.TODO);  // Nouvelle tâche = TODO
        task.setActualMinutes(0);  // Pas encore de temps enregistré
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());

        return task;
    }

    /**
     * Met à jour une entité Task existante avec les données d'un UpdateTaskRequest
     * On met à jour SEULEMENT les champs non-null
     */
    public void updateEntity(Task task, UpdateTaskRequest request) {
        if (request == null) {
            return;
        }

        // Met à jour seulement si la valeur est fournie
        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());

            // Si la tâche passe en DONE, enregistrer la date de complétion
            if (request.getStatus() == TaskStatus.DONE && task.getCompletedAt() == null) {
                task.setCompletedAt(LocalDateTime.now());
            }

            // Si la tâche repasse en TODO ou IN_PROGRESS, réinitialiser completedAt
            if (request.getStatus() != TaskStatus.DONE) {
                task.setCompletedAt(null);
            }
        }

        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        if (request.getEstimatedMinutes() != null) {
            task.setEstimatedMinutes(request.getEstimatedMinutes());
        }

        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        if (request.getGithubBranch() != null) {
            task.setGithubBranch(request.getGithubBranch());
        }

        if (request.getGithubRepo() != null) {
            task.setGithubRepo(request.getGithubRepo());
        }

        // Toujours mettre à jour la date de modification
        task.setUpdatedAt(LocalDateTime.now());
    }
}