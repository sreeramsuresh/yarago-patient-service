package com.yarago.patient.controller;

import com.yarago.common.dto.ApiResponse;
import com.yarago.patient.dto.*;
import com.yarago.patient.entity.Patient;
import com.yarago.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Patient Management
 */
@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Patient Management", description = "APIs for patient registration and management")
public class PatientController {

    private final PatientService patientService;

    @PostMapping
    @Operation(summary = "Create new patient", description = "Register a new patient with auto-generated UHID")
    public ResponseEntity<ApiResponse<PatientDTO>> createPatient(@Valid @RequestBody CreatePatientRequest request) {
        log.info("POST /api/v1/patients - Creating patient: {} {}", request.getFirstName(), request.getLastName());
        PatientDTO patient = patientService.createPatient(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Patient created successfully", patient));
    }

    @GetMapping
    @Operation(summary = "Get all patients", description = "Retrieve all patients with pagination")
    public ResponseEntity<ApiResponse<PatientSearchResponse>> getAllPatients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        log.debug("GET /api/v1/patients - page: {}, size: {}", page, size);

        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PatientSearchResponse response = patientService.getAllPatients(pageable);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get patient by ID", description = "Retrieve patient details by ID")
    public ResponseEntity<ApiResponse<PatientDTO>> getPatientById(@PathVariable Long id) {
        log.debug("GET /api/v1/patients/{} - Fetching patient", id);
        PatientDTO patient = patientService.getPatientById(id);
        return ResponseEntity.ok(ApiResponse.success(patient));
    }

    @GetMapping("/uhid/{uhid}")
    @Operation(summary = "Get patient by UHID", description = "Retrieve patient details by UHID")
    public ResponseEntity<ApiResponse<PatientDTO>> getPatientByUhid(@PathVariable String uhid) {
        log.debug("GET /api/v1/patients/uhid/{} - Fetching patient", uhid);
        PatientDTO patient = patientService.getPatientByUhid(uhid);
        return ResponseEntity.ok(ApiResponse.success(patient));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update patient", description = "Update patient details")
    public ResponseEntity<ApiResponse<PatientDTO>> updatePatient(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePatientRequest request) {

        log.info("PUT /api/v1/patients/{} - Updating patient", id);
        PatientDTO patient = patientService.updatePatient(id, request);
        return ResponseEntity.ok(ApiResponse.success("Patient updated successfully", patient));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete patient", description = "Soft delete a patient")
    public ResponseEntity<ApiResponse<Void>> deletePatient(@PathVariable Long id) {
        log.info("DELETE /api/v1/patients/{} - Deleting patient", id);
        patientService.deletePatient(id);
        return ResponseEntity.ok(ApiResponse.success("Patient deleted successfully", null));
    }

    @GetMapping("/search")
    @Operation(summary = "Search patients", description = "Search patients by name or UHID")
    public ResponseEntity<ApiResponse<PatientSearchResponse>> searchPatients(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("GET /api/v1/patients/search?query={}", query);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PatientSearchResponse response = patientService.searchPatients(query, pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Get patients by status", description = "Retrieve patients filtered by status")
    public ResponseEntity<ApiResponse<PatientSearchResponse>> getPatientsByStatus(
            @PathVariable Patient.PatientStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        log.debug("GET /api/v1/patients/status/{} - page: {}", status, page);

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        PatientSearchResponse response = patientService.getPatientsByStatus(status, pageable);

        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get patient statistics", description = "Get aggregated patient statistics")
    public ResponseEntity<ApiResponse<PatientService.PatientStatistics>> getStatistics() {
        log.debug("GET /api/v1/patients/statistics");
        PatientService.PatientStatistics stats = patientService.getStatistics();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
