package com.medtech.psn.model.dto;

import com.medtech.psn.model.ResourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class ResourceRequestDto {
    @NotNull
    private UUID hospitalId;
    
    @NotNull
    private ResourceType resourceType;
    
    @Min(1)
    private int quantityRequested;
}
