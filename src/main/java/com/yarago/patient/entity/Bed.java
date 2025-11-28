package com.yarago.patient.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Bed entity representing an IPD bed
 */
@Entity
@Table(name = "beds", indexes = {
        @Index(name = "idx_bed_id", columnList = "bed_id", unique = true),
        @Index(name = "idx_bed_number", columnList = "bed_number"),
        @Index(name = "idx_bed_ward_id", columnList = "ward_id"),
        @Index(name = "idx_bed_type", columnList = "bed_type"),
        @Index(name = "idx_bed_status", columnList = "status"),
        @Index(name = "idx_bed_is_active", columnList = "is_active"),
        @Index(name = "idx_bed_current_patient", columnList = "current_patient_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Bed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bed_id", nullable = false, unique = true, length = 50)
    private String bedId;

    @Column(name = "bed_number", nullable = false, length = 20)
    private String bedNumber;

    @Column(name = "ward_id", nullable = false)
    private Long wardId;

    @Transient
    private String wardName; // Fetched separately if needed

    @Enumerated(EnumType.STRING)
    @Column(name = "bed_type", nullable = false, length = 20)
    private BedType bedType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BedStatus status = BedStatus.AVAILABLE;

    @Column(name = "daily_charges", nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyCharges = BigDecimal.ZERO;

    // Current patient details (denormalized)
    @Column(name = "current_patient_id")
    private Long currentPatientId;

    @Column(name = "current_patient_name", length = 200)
    private String currentPatientName;

    @Column(name = "current_admission_id")
    private Long currentAdmissionId;

    @Column(name = "admission_date")
    private LocalDateTime admissionDate;

    @Column(name = "last_maintenance_date")
    private LocalDate lastMaintenanceDate;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", length = 100)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public enum BedType {
        STANDARD,
        DELUXE,
        ICU,
        ISOLATION
    }

    public enum BedStatus {
        AVAILABLE,
        OCCUPIED,
        MAINTENANCE,
        RESERVED,
        BLOCKED
    }
}
