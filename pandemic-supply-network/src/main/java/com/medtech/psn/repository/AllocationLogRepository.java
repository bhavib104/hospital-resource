package com.medtech.psn.repository;

import com.medtech.psn.model.AllocationLog;
import com.medtech.psn.model.ResourceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AllocationLogRepository extends JpaRepository<AllocationLog, UUID> {
    List<AllocationLog> findByRequest(ResourceRequest request);
}
