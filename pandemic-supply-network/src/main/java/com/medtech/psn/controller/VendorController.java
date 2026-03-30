package com.medtech.psn.controller;

import com.medtech.psn.model.Vendor;
import com.medtech.psn.model.dto.InventoryUpdateDto;
import com.medtech.psn.service.VendorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    @GetMapping
    public ResponseEntity<List<Vendor>> getAllVendors() {
        return ResponseEntity.ok(vendorService.getAllVendors());
    }

    @PutMapping("/{id}/inventory")
    public ResponseEntity<Vendor> updateInventory(@PathVariable("id") UUID id, @RequestBody InventoryUpdateDto dto) {
        return ResponseEntity.ok(vendorService.updateInventory(id, dto));
    }
}
