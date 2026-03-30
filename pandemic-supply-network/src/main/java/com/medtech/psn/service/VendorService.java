package com.medtech.psn.service;

import com.medtech.psn.model.Vendor;
import com.medtech.psn.model.dto.InventoryUpdateDto;
import com.medtech.psn.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorRepository vendorRepository;
    private final com.medtech.psn.service.KafkaProducerService kafkaProducerService;

    public List<Vendor> getAllVendors() {
        return vendorRepository.findAll();
    }

    public Vendor updateInventory(UUID id, InventoryUpdateDto dto) {
        Vendor vendor = vendorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        
        vendor.setInventory(dto.getInventory());
        Vendor saved = vendorRepository.save(vendor);
        
        kafkaProducerService.sendInventoryUpdate(id.toString(), saved.getInventory());
        
        return saved;
    }
}
