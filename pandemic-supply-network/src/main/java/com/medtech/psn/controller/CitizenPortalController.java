package com.medtech.psn.controller;

import com.medtech.psn.model.Hospital;
import com.medtech.psn.model.ResourceType;
import com.medtech.psn.repository.HospitalRepository;
import com.medtech.psn.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/citizen")
@RequiredArgsConstructor
public class CitizenPortalController {

    private final HospitalRepository hospitalRepository;

    @GetMapping("/hospitals/nearest")
    public ResponseEntity<List<Hospital>> getNearestHospitals(
            @RequestParam("latitude") double latitude,
            @RequestParam("longitude") double longitude,
            @RequestParam(name = "radiusKm", defaultValue = "10.0") double radiusKm) {
        
        List<Hospital> nearest = hospitalRepository.findAll().stream()
                .filter(h -> GeoUtils.calculateDistance(latitude, longitude, h.getLatitude(), h.getLongitude()) <= radiusKm)
                .sorted((h1, h2) -> Double.compare(
                        GeoUtils.calculateDistance(latitude, longitude, h1.getLatitude(), h1.getLongitude()),
                        GeoUtils.calculateDistance(latitude, longitude, h2.getLatitude(), h2.getLongitude())
                ))
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(nearest);
    }

    @GetMapping("/resources/availability")
    public ResponseEntity<Map<ResourceType, Integer>> getResourceAvailability(@RequestParam("hospitalId") java.util.UUID hospitalId) {
        if (!hospitalRepository.existsById(hospitalId)) {
            throw new RuntimeException("Hospital not found");
        }
        
        // In a real scenario, this would aggregate data from current requests, allocations, and inventory.
        // For this portal, we show what the hospital currently has or is assigned.
        // For now, returning a mock or simplified view.
        return ResponseEntity.ok(Map.of(
            ResourceType.OXYGEN, 10, // Mock data for now
            ResourceType.HOSPITAL_BED, 5
        ));
    }
}
