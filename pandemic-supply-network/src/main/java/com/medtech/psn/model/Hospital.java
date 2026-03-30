package com.medtech.psn.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "hospitals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hospital {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private double latitude;
    private double longitude;

    @Column(name = "urgency_level")
    private int urgencyLevel; // 1 (low) to 5 (critical)

    @Column(name = "contact_info")
    private String contactInfo;
}
