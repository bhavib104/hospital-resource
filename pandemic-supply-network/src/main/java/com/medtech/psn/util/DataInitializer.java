package com.medtech.psn.util;

import com.medtech.psn.model.*;
import com.medtech.psn.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final HospitalRepository hospitalRepository;
    private final VendorRepository vendorRepository;
    private final ResourceRequestRepository requestRepository;
    private final AllocationLogRepository allocationLogRepository;

    @Override
    public void run(String... args) {
        if (hospitalRepository.count() == 0) {
            seedHospitals();
        }
        if (vendorRepository.count() == 0) {
            seedVendors();
        }
    }

    public void resetData() {
        log.info("Resetting all demo data...");
        allocationLogRepository.deleteAll();
        requestRepository.deleteAll();
        vendorRepository.deleteAll();
        hospitalRepository.deleteAll();
        
        seedHospitals();
        seedVendors();
    }

    public void seedHospitals() {
        log.info("Seeding sample hospitals...");
        hospitalRepository.save(Hospital.builder().name("City General Hospital").latitude(12.9716).longitude(77.5946).urgencyLevel(5).build());
        hospitalRepository.save(Hospital.builder().name("St. Mary's Clinic").latitude(12.9800).longitude(77.6000).urgencyLevel(2).build());
        hospitalRepository.save(Hospital.builder().name("Emergency Care Center").latitude(12.9600).longitude(77.5800).urgencyLevel(4).build());
        
        // Expanded Dataset
        hospitalRepository.save(Hospital.builder().name("Apollo Memorial").latitude(12.9200).longitude(77.6100).urgencyLevel(3).build());
        hospitalRepository.save(Hospital.builder().name("Fortis Healthcare").latitude(12.9500).longitude(77.5300).urgencyLevel(5).build());
        hospitalRepository.save(Hospital.builder().name("Narayana Health").latitude(12.8200).longitude(77.6800).urgencyLevel(1).build());
        hospitalRepository.save(Hospital.builder().name("Manipal Hospital").latitude(12.9550).longitude(77.6450).urgencyLevel(4).build());
    }

    public void seedVendors() {
        log.info("Seeding sample vendors...");
        Map<ResourceType, Integer> inventory1 = new HashMap<>();
        inventory1.put(ResourceType.OXYGEN, 100);
        inventory1.put(ResourceType.HOSPITAL_BED, 20);
        vendorRepository.save(Vendor.builder().name("Oxygen Solutions Inc.").latitude(12.9750).longitude(77.5980).inventory(inventory1).build());

        Map<ResourceType, Integer> inventory2 = new HashMap<>();
        inventory2.put(ResourceType.OXYGEN, 50);
        inventory2.put(ResourceType.MEDICINE, 500);
        vendorRepository.save(Vendor.builder().name("MedPlus Supplies").latitude(13.0000).longitude(77.6500).inventory(inventory2).build());

        // Expanded Dataset
        Map<ResourceType, Integer> inventory3 = new HashMap<>();
        inventory3.put(ResourceType.VENTILATOR, 15);
        inventory3.put(ResourceType.PPE_KIT, 1000);
        vendorRepository.save(Vendor.builder().name("LifeCare Equipments").latitude(12.9100).longitude(77.5200).inventory(inventory3).build());

        Map<ResourceType, Integer> inventory4 = new HashMap<>();
        inventory4.put(ResourceType.OXYGEN, 200);
        inventory4.put(ResourceType.HOSPITAL_BED, 50);
        inventory4.put(ResourceType.PPE_KIT, 5000);
        vendorRepository.save(Vendor.builder().name("Global Medical Providers").latitude(12.8900).longitude(77.6500).inventory(inventory4).build());
    }
}
