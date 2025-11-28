package com.yarago.patient.controller;

import com.yarago.common.dto.ApiResponse;
import com.yarago.patient.dto.CreatePatientHistoryRequest;
import com.yarago.patient.dto.PatientHistoryDTO;
import com.yarago.patient.entity.PatientHistory;
import com.yarago.patient.service.PatientHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Patient History Management
 */
@RestController
@RequestMapping("/api/v1/patients/{patientId}/history")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Patient History", description = "APIs for patient medical history management")
public class PatientHistoryController {

    private final PatientHistoryService historyService;

    @PostMapping
    @Operation(summary = "Add patient history", description = "Add medical history record for patient")
    public ResponseEntity<ApiResponse<PatientHistoryDTO>> addHistory(
            @PathVariable Long patientId,
            @Valid @RequestBody CreatePatientHistoryRequest request) {

        log.info("POST /api/v1/patients/{}/history - Adding {} history", patientId, request.getHistoryType());
        PatientHistoryDTO history = historyService.addHistory(patientId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("History record added successfully", history));
    }

    @GetMapping
    @Operation(summary = "Get patient history", description = "Retrieve all history records for patient")
    public ResponseEntity<ApiResponse<List<PatientHistoryDTO>>> getHistory(@PathVariable Long patientId) {
        log.debug("GET /api/v1/patients/{}/history - Fetching all history", patientId);
        List<PatientHistoryDTO> history = historyService.getPatientHistory(patientId);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get history by type", description = "Retrieve history records by type")
    public ResponseEntity<ApiResponse<List<PatientHistoryDTO>>> getHistoryByType(
            @PathVariable Long patientId,
            @PathVariable PatientHistory.HistoryType type) {

        log.debug("GET /api/v1/patients/{}/history/type/{}", patientId, type);
        List<PatientHistoryDTO> history = historyService.getPatientHistoryByType(patientId, type);
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/allergies")
    @Operation(summary = "Get active allergies", description = "Retrieve active allergy records for patient")
    public ResponseEntity<ApiResponse<List<PatientHistoryDTO>>> getActiveAllergies(@PathVariable Long patientId) {
        log.debug("GET /api/v1/patients/{}/history/allergies", patientId);
        List<PatientHistoryDTO> allergies = historyService.getActiveAllergies(patientId);
        return ResponseEntity.ok(ApiResponse.success(allergies));
    }

    @PatchMapping("/{historyId}/status")
    @Operation(summary = "Update history status", description = "Activate or deactivate a history record")
    public ResponseEntity<ApiResponse<PatientHistoryDTO>> updateHistoryStatus(
            @PathVariable Long patientId,
            @PathVariable Long historyId,
            @RequestParam boolean active) {

        log.info("PATCH /api/v1/patients/{}/history/{}/status - active: {}", patientId, historyId, active);
        PatientHistoryDTO history = historyService.updateHistoryStatus(historyId, active);
        return ResponseEntity.ok(ApiResponse.success("History status updated", history));
    }

    @DeleteMapping("/{historyId}")
    @Operation(summary = "Delete history record", description = "Delete a history record")
    public ResponseEntity<ApiResponse<Void>> deleteHistory(
            @PathVariable Long patientId,
            @PathVariable Long historyId) {

        log.info("DELETE /api/v1/patients/{}/history/{}", patientId, historyId);
        historyService.deleteHistory(historyId);
        return ResponseEntity.ok(ApiResponse.success("History record deleted", null));
    }
}
