package com.devflow.infrastructure.repositories;

import com.devflow.domain.entities.CodeSnippet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeSnippetRepository extends JpaRepository<CodeSnippet, Long> {
    List<CodeSnippet> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<CodeSnippet> findByLanguage(String language);
    List<CodeSnippet> findByTaskId(Long taskId);
}
