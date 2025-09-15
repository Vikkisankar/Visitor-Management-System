package com.example.vms.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String domain;
    private String address;

    // Many companies belong to one facility
    @ManyToOne
    @JoinColumn(name = "facility_id")
    private Facility facility;
}
