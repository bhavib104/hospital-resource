package com.medtech.psn.integration;

import com.medtech.psn.model.*;
import com.medtech.psn.model.dto.ResourceRequestDto;
import com.medtech.psn.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PandemicSupplyIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private ResourceRequestRepository requestRepository;

    @Autowired
    private AllocationLogRepository allocationLogRepository;

    private Hospital hospital;
    private Vendor vendor;

    @BeforeEach
    void setUp() {
        allocationLogRepository.deleteAll();
        requestRepository.deleteAll();
        vendorRepository.deleteAll();
        hospitalRepository.deleteAll();

        hospital = hospitalRepository.save(Hospital.builder()
                .name("City General")
                .latitude(12.9716)
                .longitude(77.5946)
                .urgencyLevel(5)
                .build());

        vendor = vendorRepository.save(Vendor.builder()
                .name("Oxygen Plus")
                .latitude(12.9750)
                .longitude(77.5980)
                .inventory(new HashMap<>(Map.of(ResourceType.OXYGEN, 100)))
                .build());
    }

    @Test
    void testFullAllocationFlow() throws Exception {
        // 1. Submit Request
        ResourceRequestDto requestDto = new ResourceRequestDto();
        requestDto.setHospitalId(hospital.getId());
        requestDto.setResourceType(ResourceType.OXYGEN);
        requestDto.setQuantityRequested(50);

        mockMvc.perform(post("/api/requests")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));

        // 2. Trigger Allocation
        mockMvc.perform(post("/api/allocation/trigger"))
                .andExpect(status().isOk());

        // 3. Verify Outcome
        assertTrue(requestRepository.findAll().stream()
                .anyMatch(r -> r.getStatus() == ResourceRequest.RequestStatus.ALLOCATED));
        
        Vendor updatedVendor = vendorRepository.findById(vendor.getId()).orElseThrow();
        assertEquals(50, updatedVendor.getInventory().get(ResourceType.OXYGEN));
        
        assertFalse(allocationLogRepository.findAll().isEmpty());
    }
}
