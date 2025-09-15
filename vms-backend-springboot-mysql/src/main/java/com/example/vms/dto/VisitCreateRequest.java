package com.example.vms.dto;

import com.example.vms.enums.VisitorType;
import lombok.Data;

@Data
public class VisitCreateRequest {
    private String visitorName;
    private String visitorEmail;
    private String visitorPhone;
    private String idProofType;
    private String idProofNumber;
    private Long companyId;
    private String visitingPerson;
    private VisitorType type;
}
