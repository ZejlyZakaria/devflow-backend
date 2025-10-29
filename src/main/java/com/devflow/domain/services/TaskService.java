package com.devflow.domain.services;

import com.devflow.application.dto.request.task.CreateTaskRequest;
import com.devflow.application.dto.request.task.UpdateTaskRequest;
import com.devflow.application.dto.response.task.KanbanBoardResponse;
import com.devflow.application.dto.response.task.TaskResponse;
import com.devflow.application.mappers.TaskMapper;
import com.devflow.domain.entities.Task;
import com.devflow.domain.entities.User;
import com.devflow.domain.enums.TaskStatus;
import com.devflow.infrastructure.repositories.TaskRepository;
import com.devflow.infrastructure.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskMapper taskMapper;

    /**
     * Récupère l'utilisateur connecté depuis le contexte Spring Security
     */
    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    /**
     * Créer une nouvelle tâche
     */
    public TaskResponse createTask(CreateTaskRequest request) {
        User currentUser = getCurrentUser();

        // Convertir le request en entité
        Task task = taskMapper.toEntity(request, currentUser);

        // Sauvegarder en BDD
        Task savedTask = taskRepository.save(task);

        // Convertir en response et retourner
        return taskMapper.toResponse(savedTask);
    }

    /**
     * Récupérer toutes les tâches de l'utilisateur connecté
     */
    public List<TaskResponse> getAllTasks() {
        User currentUser = getCurrentUser();

        // Récupérer les tâches triées par date de création (plus récentes d'abord)
        List<Task> tasks = taskRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());

        // Convertir chaque Task en TaskResponse
        return tasks.stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer une tâche par son ID
     */
    public TaskResponse getTaskById(Long taskId) {
        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à l'utilisateur connecté
        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission to access this task");
        }

        return taskMapper.toResponse(task);
    }

    /**
     * Mettre à jour une tâche
     */
    public TaskResponse updateTask(Long taskId, UpdateTaskRequest request) {
        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à l'utilisateur connecté
        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission to update this task");
        }

        // Mettre à jour l'entité avec les nouvelles données
        taskMapper.updateEntity(task, request);

        // Sauvegarder les changements
        Task updatedTask = taskRepository.save(task);

        return taskMapper.toResponse(updatedTask);
    }

    /**
     * Supprimer une tâche
     */
    public void deleteTask(Long taskId) {
        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à l'utilisateur connecté
        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission to delete this task");
        }

        taskRepository.deleteById(taskId);
    }

    /**
     * Changer le statut d'une tâche (pour le drag & drop du Kanban)
     */
    public TaskResponse updateTaskStatus(Long taskId, TaskStatus newStatus) {
        User currentUser = getCurrentUser();

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + taskId));

        // Vérifier que la tâche appartient à l'utilisateur connecté
        if (!task.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You don't have permission to update this task");
        }

        // Changer le statut
        task.setStatus(newStatus);

        // Si passe à DONE, enregistrer la date de complétion
        if (newStatus == TaskStatus.DONE && task.getCompletedAt() == null) {
            task.setCompletedAt(LocalDateTime.now());
        }

        // Si repasse à TODO ou IN_PROGRESS, réinitialiser completedAt
        if (newStatus != TaskStatus.DONE) {
            task.setCompletedAt(null);
        }

        task.setUpdatedAt(LocalDateTime.now());

        Task updatedTask = taskRepository.save(task);

        return taskMapper.toResponse(updatedTask);
    }

    /**
     * Récupérer les tâches organisées en board Kanban (3 colonnes)
     */
    public KanbanBoardResponse getKanbanBoard() {
        User currentUser = getCurrentUser();

        // Récupérer toutes les tâches de l'utilisateur
        List<Task> allTasks = taskRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId());

        // Filtrer par statut
        List<TaskResponse> todoTasks = allTasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.TODO)
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        List<TaskResponse> inProgressTasks = allTasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.IN_PROGRESS)
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        List<TaskResponse> doneTasks = allTasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.DONE)
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());

        // Créer la réponse Kanban
        KanbanBoardResponse kanban = new KanbanBoardResponse();
        kanban.setTodo(todoTasks);
        kanban.setInProgress(inProgressTasks);
        kanban.setDone(doneTasks);

        // Stats
        kanban.setTotalTasks(allTasks.size());
        kanban.setCompletedTasks(doneTasks.size());
        kanban.setInProgressTasks(inProgressTasks.size());

        return kanban;
    }

    /**
     * Récupérer les tâches filtrées par statut
     */
    public List<TaskResponse> getTasksByStatus(TaskStatus status) {
        User currentUser = getCurrentUser();

        List<Task> tasks = taskRepository.findByUserIdAndStatus(currentUser.getId(), status);

        return tasks.stream()
                .map(taskMapper::toResponse)
                .collect(Collectors.toList());
    }
}