package com.devflow.infrastructure.repositories;

import com.devflow.domain.entities.TimeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface TimeLogRepository extends JpaRepository<TimeLog, Long> {
    List<TimeLog> findByTaskIdOrderByStartTimeDesc(Long taskId);
    List<TimeLog> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime start, LocalDateTime end);

    @Query("SELECT SUM(tl.durationMinutes) FROM TimeLog tl WHERE tl.task.id = :taskId")
    Integer sumDurationByTaskId(Long taskId);

    List<TimeLog> findByUserIdAndEndTimeIsNull(Long userId);

    List<TimeLog> findByUserIdOrderByStartTimeDesc(Long userId);

}
