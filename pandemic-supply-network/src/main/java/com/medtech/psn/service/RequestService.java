package com.medtech.psn.service;

import com.medtech.psn.model.*;
import com.medtech.psn.model.dto.ResourceRequestDto;
import com.medtech.psn.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RequestService {

    private final ResourceRequestRepository requestRepository;
    private final HospitalRepository hospitalRepository;

    public ResourceRequest submitRequest(ResourceRequestDto dto) {
        Hospital hospital = hospitalRepository.findById(dto.getHospitalId())
                .orElseThrow(() -> new RuntimeException("Hospital not found"));

        ResourceRequest request = ResourceRequest.builder()
                .hospital(hospital)
                .resourceType(dto.getResourceType())
                .quantityRequested(dto.getQuantityRequested())
                .status(ResourceRequest.RequestStatus.PENDING)
                .build();

        return requestRepository.save(request);
    }

    public List<ResourceRequest> getRequestsByHospital(UUID hospitalId) {
        // Simplified: Fetch all and filter or add custom query to repository
        return requestRepository.findAll().stream()
                .filter(r -> r.getHospital().getId().equals(hospitalId))
                .toList();
    }
}
