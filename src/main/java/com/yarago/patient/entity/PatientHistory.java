package com.yarago.patient.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Patient History entity for tracking medical, surgical, family history and allergies
 */
@Entity
@Table(name = "patient_history", indexes = {
        @Index(name = "idx_history_patient", columnList = "patient_id"),
        @Index(name = "idx_history_type", columnList = "history_type"),
        @Index(name = "idx_history_recorded_date", columnList = "recorded_date")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class PatientHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "patient_id", nullable = false)
    private Long patientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "history_type", nullable = false, length = 20)
    private HistoryType historyType;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "recorded_date")
    private LocalDate recordedDate;

    @Column(name = "recorded_by", length = 100)
    private String recordedBy;

    @Column(name = "severity", length = 20)
    private String severity; // For allergies: MILD, MODERATE, SEVERE

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum HistoryType {
        MEDICAL,    // Medical conditions/diseases
        SURGICAL,   // Previous surgeries
        FAMILY,     // Family medical history
        ALLERGY     // Allergies to medications, food, etc.
    }
}
