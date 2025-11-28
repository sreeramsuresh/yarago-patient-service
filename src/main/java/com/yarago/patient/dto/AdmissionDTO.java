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
public class AdmissionDTO {
    private String id;
    private String admissionId;
    private String admissionNumber;

    // Patient details
    private String patientId;
    private String patientName;
    private String patientUhid;
    private String patientPhone;
    private Integer patientAge;
    private String patientGender;

    // Admission details
    private String admissionDate;
    private String admissionTime;
    private String admissionType;
    private String admissionCategory;

    // Ward and bed allocation
    private String wardId;
    private String wardName;
    private String bedId;
    private String bedNumber;

    // Medical details
    private String primaryDoctorId;
    private String primaryDoctorName;
    private String departmentId;
    private String departmentName;
    private String provisionalDiagnosis;
    private String chiefComplaint;
    private String medicalHistory;
    private String allergies;

    // Admission vitals
    private BigDecimal temperature;
    private String bloodPressure;
    private Integer pulse;
    private Integer respiratoryRate;
    private Integer spo2;
    private BigDecimal weight;
    private BigDecimal height;

    // Status and discharge
    private String status;
    private String dischargeDate;
    private String dischargeTime;
    private String dischargeSummary;
    private String dischargeType;
    private String dischargedBy;
    private String dischargedByName;

    // Financial
    private BigDecimal advanceAmount;
    private BigDecimal estimatedCharges;
    private BigDecimal totalCharges;
    private BigDecimal paidAmount;
    private BigDecimal balanceAmount;

    // Additional info
    private String attendantName;
    private String attendantPhone;
    private String attendantRelation;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String specialInstructions;

    // Insurance
    private String insuranceProvider;
    private String insurancePolicyNumber;
    private String insuranceClaimNumber;

    // Metadata
    private String branchId;
    private String createdBy;
    private String createdByName;
    private String createdAt;
    private String updatedAt;
}
