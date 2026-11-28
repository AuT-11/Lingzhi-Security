package com.chainera.sentinelbackend.repository;

import com.chainera.sentinelbackend.model.StoredResource;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StoredResourceRepository extends JpaRepository<StoredResource, String> {
    Optional<StoredResource> findByFileIdAndUserId(String fileId, long userId);
}
