package com.medtech.psn.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "vendors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vendor {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private double latitude;
    private double longitude;

    @ElementCollection
    @CollectionTable(name = "vendor_inventory", joinColumns = @JoinColumn(name = "vendor_id"))
    @MapKeyColumn(name = "resource_type")
    @Column(name = "quantity")
    @Enumerated(EnumType.STRING)
    private Map<ResourceType, Integer> inventory;
}
