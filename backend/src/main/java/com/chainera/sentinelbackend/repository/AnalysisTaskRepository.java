package com.chainera.sentinelbackend.repository;

import com.chainera.sentinelbackend.model.AnalysisTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AnalysisTaskRepository extends JpaRepository<AnalysisTask, String> {

    Optional<AnalysisTask> findByTaskIdAndUserId(String taskId, Long userId);

    Optional<AnalysisTask> findFirstByUserIdOrderByCreatedAtDesc(Long userId);

    List<AnalysisTask> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);
}
