package com.medtech.psn.controller;

import com.medtech.psn.engine.ResourceAllocator;
import com.medtech.psn.model.AllocationLog;
import com.medtech.psn.repository.AllocationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allocation")
@RequiredArgsConstructor
public class AllocationController {

    private final ResourceAllocator resourceAllocator;
    private final AllocationLogRepository allocationLogRepository;
    private final com.medtech.psn.util.DataInitializer dataInitializer;

    @PostMapping("/trigger")
    public ResponseEntity<String> triggerAllocation() {
        resourceAllocator.runAllocationProcess();
        return ResponseEntity.ok("Allocation process triggered and completed.");
    }

    @PostMapping("/reset")
    public ResponseEntity<String> resetDemo() {
        dataInitializer.resetData();
        return ResponseEntity.ok("Demo state reset to initial values.");
    }

    @GetMapping("/logs")
    public ResponseEntity<List<AllocationLog>> getAllocationLogs() {
        return ResponseEntity.ok(allocationLogRepository.findAll());
    }

    @GetMapping("/stats")
    public ResponseEntity<java.util.Map<String, Object>> getAllocationStats() {
        List<AllocationLog> logs = allocationLogRepository.findAll();
        int totalUnits = logs.stream().mapToInt(AllocationLog::getQuantityAllocated).sum();
        long totalAllocations = logs.size();
        
        return ResponseEntity.ok(java.util.Map.of(
            "totalUnitsAllocated", totalUnits,
            "totalAllocationEvents", totalAllocations
        ));
    }
}
