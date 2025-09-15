package com.example.vms.dto;

import com.example.vms.enums.VisitorType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PreRegisterRequest {
    @NotBlank private String visitorName;
    private String visitorEmail;
    private String visitorPhone;
    private String idProofType;
    private String idProofNumber;
    @NotNull private Long companyId;
    @NotBlank private String visitingPerson;
    @NotNull private VisitorType type;
}
