package com.medtech.psn.service;

import com.medtech.psn.model.AllocationLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ALLOCATION_TOPIC = "allocation-events";
    private static final String INVENTORY_TOPIC = "inventory-updates";

    public void sendAllocationEvent(AllocationLog logEntry) {
        try {
            log.info("Sending allocation event to Kafka: {}", logEntry.getId());
            kafkaTemplate.send(ALLOCATION_TOPIC, logEntry.getId().toString(), logEntry);
        } catch (Exception e) {
            log.warn("Kafka broker unreachable (Offline mode). Skipping event emission for Allocation: {}", logEntry.getId());
        }
    }

    public void sendInventoryUpdate(String vendorId, Object inventory) {
        try {
            log.info("Sending inventory update to Kafka for vendor: {}", vendorId);
            kafkaTemplate.send(INVENTORY_TOPIC, vendorId, inventory);
        } catch (Exception e) {
            log.warn("Kafka broker unreachable (Offline mode). Skipping event emission for Vendor: {}", vendorId);
        }
    }
}
