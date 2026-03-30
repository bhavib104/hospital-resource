package com.medtech.psn.controller;

import com.medtech.psn.model.ResourceRequest;
import com.medtech.psn.model.dto.ResourceRequestDto;
import com.medtech.psn.service.RequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestService requestService;

    @PostMapping
    public ResponseEntity<ResourceRequest> createRequest(@Valid @RequestBody ResourceRequestDto dto) {
        return ResponseEntity.ok(requestService.submitRequest(dto));
    }

    @GetMapping("/hospital/{hospitalId}")
    public ResponseEntity<List<ResourceRequest>> getHospitalRequests(@PathVariable("hospitalId") UUID hospitalId) {
        return ResponseEntity.ok(requestService.getRequestsByHospital(hospitalId));
    }
}
