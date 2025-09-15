package com.example.vms.entity;

import com.example.vms.enums.VisitStatus;
import com.example.vms.enums.VisitorType;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
public class Visit {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, cascade = CascadeType.ALL)
    private Visitor visitor;

    @ManyToOne(optional = false)
    private Company visitingCompany;

    private String visitingPerson; // host name or email (simplified)

    @Enumerated(EnumType.STRING)
    private VisitorType type;

    private LocalDateTime requestedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime checkInAt;
    private LocalDateTime checkOutAt;

    @Enumerated(EnumType.STRING)
    private VisitStatus status;

    private String passCode;
}
