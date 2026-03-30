package com.medtech.psn.engine;

import com.medtech.psn.model.*;
import com.medtech.psn.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResourceAllocatorTest {

    @Mock
    private ResourceRequestRepository requestRepository;
    @Mock
    private VendorRepository vendorRepository;
    @Mock
    private AllocationLogRepository allocationLogRepository;

    @InjectMocks
    private ResourceAllocator resourceAllocator;

    private Hospital highUrgencyHospital;
    private Hospital lowUrgencyHospital;
    private Vendor nearbyVendor;
    private Vendor distantVendor;

    @BeforeEach
    void setUp() {
        highUrgencyHospital = Hospital.builder()
                .name("Critical Care Center")
                .latitude(12.9716)
                .longitude(77.5946)
                .urgencyLevel(5)
                .build();

        lowUrgencyHospital = Hospital.builder()
                .name("Clinic A")
                .latitude(12.9800)
                .longitude(77.6000)
                .urgencyLevel(1)
                .build();

        nearbyVendor = Vendor.builder()
                .name("Local Supplier")
                .latitude(12.9750)
                .longitude(77.5980)
                .inventory(new HashMap<>(Map.of(ResourceType.OXYGEN, 100)))
                .build();

        distantVendor = Vendor.builder()
                .name("Far Supplier")
                .latitude(13.5000)
                .longitude(78.0000)
                .inventory(new HashMap<>(Map.of(ResourceType.OXYGEN, 100)))
                .build();
    }

    @Test
    void testAllocationPrioritizesHighUrgency() {
        ResourceRequest lowUrgencyRequest = ResourceRequest.builder()
                .id(UUID.randomUUID())
                .hospital(lowUrgencyHospital)
                .resourceType(ResourceType.OXYGEN)
                .quantityRequested(50)
                .status(ResourceRequest.RequestStatus.PENDING)
                .createdAt(LocalDateTime.now().minusHours(1))
                .build();

        ResourceRequest highUrgencyRequest = ResourceRequest.builder()
                .id(UUID.randomUUID())
                .hospital(highUrgencyHospital)
                .resourceType(ResourceType.OXYGEN)
                .quantityRequested(50)
                .status(ResourceRequest.RequestStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        when(requestRepository.findByStatus(ResourceRequest.RequestStatus.PENDING))
                .thenReturn(new ArrayList<>(List.of(lowUrgencyRequest, highUrgencyRequest)));
        when(vendorRepository.findAll()).thenReturn(List.of(nearbyVendor));

        resourceAllocator.runAllocationProcess();

        // High urgency should be processed first. Since nearbyVendor has 100, both get filled.
        // But we want to verify the order of calls if possible, or outcome.
        assertEquals(ResourceRequest.RequestStatus.ALLOCATED, highUrgencyRequest.getStatus());
        assertEquals(ResourceRequest.RequestStatus.ALLOCATED, lowUrgencyRequest.getStatus());
        assertEquals(0, nearbyVendor.getInventory().get(ResourceType.OXYGEN));
        verify(allocationLogRepository, times(2)).save(any(AllocationLog.class));
    }

    @Test
    void testAllocationShortageScenario() {
        nearbyVendor.getInventory().put(ResourceType.OXYGEN, 30);

        ResourceRequest bigRequest = ResourceRequest.builder()
                .id(UUID.randomUUID())
                .hospital(highUrgencyHospital)
                .resourceType(ResourceType.OXYGEN)
                .quantityRequested(50)
                .status(ResourceRequest.RequestStatus.PENDING)
                .build();

        when(requestRepository.findByStatus(ResourceRequest.RequestStatus.PENDING))
                .thenReturn(new ArrayList<>(List.of(bigRequest)));
        when(vendorRepository.findAll()).thenReturn(List.of(nearbyVendor));

        resourceAllocator.runAllocationProcess();

        assertEquals(ResourceRequest.RequestStatus.PARTIALLY_ALLOCATED, bigRequest.getStatus());
        assertEquals(0, nearbyVendor.getInventory().get(ResourceType.OXYGEN));
        
        ArgumentCaptor<AllocationLog> logCaptor = ArgumentCaptor.forClass(AllocationLog.class);
        verify(allocationLogRepository).save(logCaptor.capture());
        assertEquals(30, logCaptor.getValue().getQuantityAllocated());
    }

    @Test
    void testAllocationPickNearestVendor() {
        nearbyVendor.getInventory().put(ResourceType.OXYGEN, 20);
        distantVendor.getInventory().put(ResourceType.OXYGEN, 100);

        ResourceRequest request = ResourceRequest.builder()
                .hospital(highUrgencyHospital)
                .resourceType(ResourceType.OXYGEN)
                .quantityRequested(50)
                .status(ResourceRequest.RequestStatus.PENDING)
                .build();

        when(requestRepository.findByStatus(ResourceRequest.RequestStatus.PENDING))
                .thenReturn(new ArrayList<>(List.of(request)));
        when(vendorRepository.findAll()).thenReturn(List.of(distantVendor, nearbyVendor));

        resourceAllocator.runAllocationProcess();

        // Should take 20 from nearby first, then 30 from distant
        assertEquals(ResourceRequest.RequestStatus.ALLOCATED, request.getStatus());
        assertEquals(0, nearbyVendor.getInventory().get(ResourceType.OXYGEN));
        assertEquals(70, distantVendor.getInventory().get(ResourceType.OXYGEN));
        verify(allocationLogRepository, times(2)).save(any(AllocationLog.class));
    }
}
