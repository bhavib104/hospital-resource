package com.medtech.psn.model.dto;

import com.medtech.psn.model.ResourceType;
import lombok.Data;

import java.util.Map;

@Data
public class InventoryUpdateDto {
    private Map<ResourceType, Integer> inventory;
}
