package com.chainera.sentinelbackend.repository;

import com.chainera.sentinelbackend.model.Guardian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GuardianRepository extends JpaRepository<Guardian, Long> {

    List<Guardian> findByUserIdOrderByGuardianIdDesc(Long userId);

    Optional<Guardian> findByGuardianIdAndUserId(Long guardianId, Long userId);
}
