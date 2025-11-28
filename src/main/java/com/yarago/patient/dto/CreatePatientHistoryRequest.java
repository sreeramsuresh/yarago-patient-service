package com.yarago.patient.dto;

import com.yarago.patient.entity.PatientHistory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating patient history
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePatientHistoryRequest {

    @NotNull(message = "History type is required")
    private PatientHistory.HistoryType historyType;

    @NotBlank(message = "Description is required")
    @Size(min = 5, max = 2000, message = "Description must be between 5 and 2000 characters")
    private String description;

    @Size(max = 1000, message = "Notes must not exceed 1000 characters")
    private String notes;

    private LocalDate recordedDate;

    private String severity; // For allergies: MILD, MODERATE, SEVERE

    private Boolean active = true;
}
