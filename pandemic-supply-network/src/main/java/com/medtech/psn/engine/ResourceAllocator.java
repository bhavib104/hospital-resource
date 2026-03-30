package com.medtech.psn.engine;
import com.medtech.psn.model.*;
import com.medtech.psn.model.ResourceRequest.RequestStatus;
import com.medtech.psn.repository.*;
import com.medtech.psn.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResourceAllocator {

    private final ResourceRequestRepository requestRepository;
    private final VendorRepository vendorRepository;
    private final AllocationLogRepository allocationLogRepository;
    private final com.medtech.psn.service.KafkaProducerService kafkaProducerService;

    

    @Transactional
    public void runAllocationProcess() {
        log.info("Starting Resource Allocation Process...");

        List<ResourceRequest> pendingRequests = requestRepository.findByStatus(RequestStatus.PENDING);
        if (pendingRequests.isEmpty()) {
            log.info("No pending requests to process.");
            return;
        }

        List<Vendor> vendors = vendorRepository.findAll();
        
        // 1. Minimum Allocation (Equity): Ensure every hospital gets at least 10% (up to availability)
        // This addresses the requirement that "every hospital should receive essential supplies regardless of urgency"
        
        log.info("Phase 1: Minimum Equity Allocation...");
        for (ResourceRequest request : pendingRequests) {
            allocateMinimum(request, vendors);
        }

        // 2. Priority Allocation: Rank requests by urgency (desc) and then by timestamp (asc)
        log.info("Phase 2: Priority-based Allocation...");
        pendingRequests.sort(Comparator.comparing(r -> r.getHospital().getUrgencyLevel(), Comparator.reverseOrder()));
        // Note: Sort already handled by .sort() above. Sorting for remaining needs.

        for (ResourceRequest request : pendingRequests) {
            if (request.getStatus() != RequestStatus.ALLOCATED) {
                allocateRemaining(request, vendors);
            }
        }

        log.info("Resource Allocation Process completed.");
    }

    private void allocateMinimum(ResourceRequest request, List<Vendor> vendors) {
        int minToAllocate = Math.max(1, (int) (request.getQuantityRequested() * 0.1)); // 10% minimum
        
        allocateFromVendors(request, vendors, minToAllocate, "PHASE 1 (10% EQUITY SURVIVAL LINE)");
    }

    private void allocateRemaining(ResourceRequest request, List<Vendor> vendors) {
        int totalNeeded = request.getQuantityRequested();
        int alreadyAllocated = getTotalAllocatedForRequest(request);
        int remaining = totalNeeded - alreadyAllocated;

        if (remaining > 0) {
            allocateFromVendors(request, vendors, remaining, "PHASE 2 (URGENCY & HAVERSINE PROXIMITY)");
        }
    }

    private void allocateFromVendors(ResourceRequest request, List<Vendor> vendors, int quantityToTake, String phase) {
        ResourceType type = request.getResourceType();
        Hospital hospital = request.getHospital();

        List<Vendor> capableVendors = vendors.stream()
                .filter(v -> v.getInventory().getOrDefault(type, 0) > 0)
                .sorted(Comparator.comparingDouble(v -> 
                    GeoUtils.calculateDistance(hospital.getLatitude(), hospital.getLongitude(), 
                                               v.getLatitude(), v.getLongitude())))
                .toList();

        int totalAllocatedInThisCall = 0;

        for (Vendor vendor : capableVendors) {
            if (totalAllocatedInThisCall >= quantityToTake) break;

            int available = vendor.getInventory().get(type);
            int toTake = Math.min(available, quantityToTake - totalAllocatedInThisCall);

            if (toTake > 0) {
                vendor.getInventory().put(type, available - toTake);
                
                AllocationLog logEntry = AllocationLog.builder()
                        .request(request)
                        .vendor(vendor)
                        .quantityAllocated(toTake)
                        .allocationPhase(phase)
                        .build();
                allocationLogRepository.save(logEntry);
                kafkaProducerService.sendAllocationEvent(logEntry);

                vendorRepository.save(vendor); // Persist inventory change
                totalAllocatedInThisCall += toTake;
            }
        }

        updateRequestStatus(request);
    }

    private int getTotalAllocatedForRequest(ResourceRequest request) {
        return allocationLogRepository.findByRequest(request).stream()
                .mapToInt(AllocationLog::getQuantityAllocated)
                .sum();
    }

    private void updateRequestStatus(ResourceRequest request) {
        int totalAllocated = getTotalAllocatedForRequest(request);
        int quantityNeeded = request.getQuantityRequested();

        if (totalAllocated == 0) {
            request.setStatus(RequestStatus.PENDING);
        } else if (totalAllocated < quantityNeeded) {
            request.setStatus(RequestStatus.PARTIALLY_ALLOCATED);
        } else {
            request.setStatus(RequestStatus.ALLOCATED);
        }
        requestRepository.save(request);
    }
}
