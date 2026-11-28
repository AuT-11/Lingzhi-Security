package com.chainera.sentinelbackend.repository;

import com.chainera.sentinelbackend.model.GeneratedReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GeneratedReportRepository extends JpaRepository<GeneratedReport, Long> {

    Optional<GeneratedReport> findByReportIdAndUserId(Long reportId, Long userId);
}
