package com.devflow.domain.entities;

import com.devflow.domain.enums.Priority;
import com.devflow.domain.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "tasks")
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    private TaskStatus status; // TODO, IN_PROGRESS, DONE

    @Enumerated(EnumType.STRING)
    private Priority priority; // LOW, MEDIUM, HIGH, URGENT

    private Integer estimatedMinutes; // temps estimé
    private Integer actualMinutes; // temps réel (calculé depuis TimeLogs)

    private String githubBranch; // branche associée
    private String githubRepo;

    private LocalDateTime dueDate;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    private List<TimeLog> timeLogs;

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    private List<CodeSnippet> codeSnippets;
}
