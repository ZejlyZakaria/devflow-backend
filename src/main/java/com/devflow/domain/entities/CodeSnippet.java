package com.devflow.domain.entities;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "code_snippets")
public class CodeSnippet {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    @Column(columnDefinition = "TEXT")
    private String code;
    private String language; // java, javascript, python...

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    private List<String> tags;

    @ManyToOne
    @JoinColumn(name = "task_id")
    private Task task; // snippet lié à une tâche (optionnel)

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
