package com.example.vms.entity;

import jakarta.persistence.*;
import lombok.*;
import com.example.vms.enums.Role;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
public class UserAccount {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @ManyToOne
    private Company company;

    @Enumerated(EnumType.STRING)  // store enum as String (e.g., "ADMIN")
    private Role role; // ADMIN, HOST, RECEPTION
}
