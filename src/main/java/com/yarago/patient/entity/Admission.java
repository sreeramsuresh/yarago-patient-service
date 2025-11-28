package com.yarago.patient.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Admission entity representing an IPD patient admission
 */
@Entity
@Table(name = "admissions", indexes = {
        @Index(name = "idx_admission_id", columnList = "admission_id", unique = true),
        @Index(name = "idx_admission_number", columnList = "admission_number", unique = true),
        @Index(name = "idx_admission_patient_id", columnList = "patient_id"),
        @Index(name = "idx_admission_patient_uhid", columnList = "patient_uhid"),
        @Index(name = "idx_admission_ward_id", columnList = "ward_id"),
        @Index(name = "idx_admission_bed_id", columnList = "bed_id"),
        @Index(name = "idx_admission_status", columnList = "status"),
        @Index(name = "idx_admission_date", columnList = "admission_date"),
        @Index(name = "idx_admission_branch_id", columnList = "branch_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Admission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "admission_id", nullable = false, unique = true, length = 50)
    private String admissionId;

    @Column(name = "admission_number", nullable = false, unique = true, length = 50)
    private String admissionNumber;

    // Patient details (denormalized)
    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Column(name = "patient_name", nullable = false, length = 200)
    private String patientName;

    @Column(name = "patient_uhid", nullable = false, length = 20)
    private String patientUhid;

    @Column(name = "patient_phone", length = 20)
    private String patientPhone;

    @Column(name = "patient_age")
    private Integer patientAge;

    @Column(name = "patient_gender", length = 10)
    private String patientGender;

    // Admission details
    @Column(name = "admission_date", nullable = false)
    private LocalDate admissionDate;

    @Column(name = "admission_time", nullable = false)
    private LocalTime admissionTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "admission_type", nullable = false, length = 20)
    private AdmissionType admissionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "admission_category", nullable = false, length = 20)
    private AdmissionCategory admissionCategory;

    // Ward and bed allocation
    @Column(name = "ward_id", nullable = false)
    private Long wardId;

    @Column(name = "ward_name", nullable = false, length = 100)
    private String wardName;

    @Column(name = "bed_id", nullable = false)
    private Long bedId;

    @Column(name = "bed_number", nullable = false, length = 20)
    private String bedNumber;

    // Medical details
    @Column(name = "primary_doctor_id", nullable = false, length = 50)
    private String primaryDoctorId;

    @Column(name = "primary_doctor_name", nullable = false, length = 100)
    private String primaryDoctorName;

    @Column(name = "department_id", nullable = false, length = 50)
    private String departmentId;

    @Column(name = "department_name", nullable = false, length = 100)
    private String departmentName;

    @Column(name = "provisional_diagnosis", nullable = false, columnDefinition = "TEXT")
    private String provisionalDiagnosis;

    @Column(name = "chief_complaint", nullable = false, columnDefinition = "TEXT")
    private String chiefComplaint;

    @Column(name = "medical_history", columnDefinition = "TEXT")
    private String medicalHistory;

    @Column(name = "allergies", columnDefinition = "TEXT")
    private String allergies;

    // Admission vitals
    @Column(name = "temperature", precision = 4, scale = 1)
    private BigDecimal temperature;

    @Column(name = "blood_pressure", length = 20)
    private String bloodPressure;

    @Column(name = "pulse")
    private Integer pulse;

    @Column(name = "respiratory_rate")
    private Integer respiratoryRate;

    @Column(name = "spo2")
    private Integer spo2;

    @Column(name = "weight", precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(name = "height", precision = 5, scale = 2)
    private BigDecimal height;

    // Status and discharge
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AdmissionStatus status = AdmissionStatus.ADMITTED;

    @Column(name = "discharge_date")
    private LocalDate dischargeDate;

    @Column(name = "discharge_time")
    private LocalTime dischargeTime;

    @Column(name = "discharge_summary", columnDefinition = "TEXT")
    private String dischargeSummary;

    @Enumerated(EnumType.STRING)
    @Column(name = "discharge_type", length = 30)
    private DischargeType dischargeType;

    @Column(name = "discharged_by", length = 50)
    private String dischargedBy;

    @Column(name = "discharged_by_name", length = 100)
    private String dischargedByName;

    // Financial
    @Column(name = "advance_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal advanceAmount = BigDecimal.ZERO;

    @Column(name = "estimated_charges", nullable = false, precision = 10, scale = 2)
    private BigDecimal estimatedCharges = BigDecimal.ZERO;

    @Column(name = "total_charges", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalCharges = BigDecimal.ZERO;

    @Column(name = "paid_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(name = "balance_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal balanceAmount = BigDecimal.ZERO;

    // Additional info
    @Column(name = "attendant_name", length = 100)
    private String attendantName;

    @Column(name = "attendant_phone", length = 20)
    private String attendantPhone;

    @Column(name = "attendant_relation", length = 50)
    private String attendantRelation;

    @Column(name = "emergency_contact_name", length = 100)
    private String emergencyContactName;

    @Column(name = "emergency_contact_phone", length = 20)
    private String emergencyContactPhone;

    @Column(name = "special_instructions", columnDefinition = "TEXT")
    private String specialInstructions;

    // Insurance
    @Column(name = "insurance_provider", length = 100)
    private String insuranceProvider;

    @Column(name = "insurance_policy_number", length = 50)
    private String insurancePolicyNumber;

    @Column(name = "insurance_claim_number", length = 50)
    private String insuranceClaimNumber;

    // Metadata
    @Column(name = "branch_id", nullable = false, length = 50)
    private String branchId;

    @Column(name = "created_by", nullable = false, length = 50)
    private String createdBy;

    @Column(name = "created_by_name", nullable = false, length = 100)
    private String createdByName;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by", length = 50)
    private String updatedBy;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public enum AdmissionType {
        EMERGENCY,
        PLANNED,
        TRANSFER
    }

    public enum AdmissionCategory {
        SURGERY,
        OBSERVATION,
        TREATMENT
    }

    public enum AdmissionStatus {
        ADMITTED,
        DISCHARGED,
        TRANSFERRED,
        ABSCONDED,
        DECEASED
    }

    public enum DischargeType {
        NORMAL,
        AGAINST_MEDICAL_ADVICE,
        ABSCONDED,
        LAMA,
        DEATH
    }
}
