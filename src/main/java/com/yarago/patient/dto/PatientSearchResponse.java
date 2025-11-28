package com.yarago.patient.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for patient search with pagination
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientSearchResponse {

    private List<PatientDTO> patients;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}
