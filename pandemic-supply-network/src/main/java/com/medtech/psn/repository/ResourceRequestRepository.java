package com.medtech.psn.repository;

import com.medtech.psn.model.ResourceRequest;
import com.medtech.psn.model.ResourceRequest.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResourceRequestRepository extends JpaRepository<ResourceRequest, UUID> {
    List<ResourceRequest> findByStatus(RequestStatus status);
}
