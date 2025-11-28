package com.yarago.patient.dto;

import com.yarago.patient.entity.PatientHistory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for PatientHistory entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientHistoryDTO {

    private Long id;
    private Long patientId;
    private PatientHistory.HistoryType historyType;
    private String description;
    private String notes;
    private LocalDate recordedDate;
    private String recordedBy;
    private String severity;
    private Boolean active;
    private LocalDateTime createdAt;
}
