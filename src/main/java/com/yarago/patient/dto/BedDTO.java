package com.yarago.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BedDTO {
    private String id;
    private String bedId;
    private String bedNumber;
    private String wardId;
    private String wardName;
    private String bedType;
    private String status;
    private BigDecimal dailyCharges;
    private String currentPatientId;
    private String currentPatientName;
    private String currentAdmissionId;
    private String admissionDate;
    private String lastMaintenanceDate;
    private String notes;
    private Boolean isActive;
    private String createdAt;
    private String updatedAt;
}
