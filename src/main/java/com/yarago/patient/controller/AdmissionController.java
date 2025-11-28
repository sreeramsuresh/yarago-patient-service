package com.yarago.patient.controller;

import com.yarago.common.dto.ApiResponse;
import com.yarago.patient.dto.AdmissionDTO;
import com.yarago.patient.service.AdmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Admission Management
 */
@RestController
@RequestMapping("/api/v1/admissions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Admission Management", description = "APIs for IPD admission management")
public class AdmissionController {

    private final AdmissionService admissionService;

    @GetMapping
    @Operation(summary = "Get all admissions", description = "Retrieve all admissions with pagination and filters")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllAdmissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long wardId,
            @RequestParam(required = false) String departmentId,
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) String branchId) {

        log.info("GET /api/v1/admissions - page: {}, size: {}, status: {}, wardId: {}, departmentId: {}, patientId: {}, branchId: {}",
                page, size, status, wardId, departmentId, patientId, branchId);

        try {
            Sort sort = sortDir.equalsIgnoreCase("ASC")
                    ? Sort.by(sortBy).ascending()
                    : Sort.by(sortBy).descending();
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<AdmissionDTO> admissions = admissionService.getAllAdmissions(
                    pageable, status, wardId, departmentId, patientId, branchId
            );

            // Format response to match frontend PagedResponse structure
            Map<String, Object> response = new HashMap<>();
            response.put("content", admissions.getContent());
            response.put("totalElements", admissions.getTotalElements());
            response.put("totalPages", admissions.getTotalPages());
            response.put("number", admissions.getNumber());
            response.put("size", admissions.getSize());
            response.put("first", admissions.isFirst());
            response.put("last", admissions.isLast());

            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.error("Error fetching admissions", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch admissions: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get admission by ID", description = "Retrieve admission details by ID")
    public ResponseEntity<ApiResponse<AdmissionDTO>> getAdmissionById(@PathVariable Long id) {
        log.info("GET /api/v1/admissions/{}", id);

        try {
            AdmissionDTO admission = admissionService.getAdmissionById(id);
            return ResponseEntity.ok(ApiResponse.success(admission));
        } catch (RuntimeException e) {
            log.error("Admission not found: {}", id, e);
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching admission", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch admission: " + e.getMessage()));
        }
    }

    @GetMapping("/number/{admissionNumber}")
    @Operation(summary = "Get admission by number", description = "Retrieve admission details by admission number")
    public ResponseEntity<ApiResponse<AdmissionDTO>> getAdmissionByNumber(@PathVariable String admissionNumber) {
        log.info("GET /api/v1/admissions/number/{}", admissionNumber);

        try {
            AdmissionDTO admission = admissionService.getAdmissionByNumber(admissionNumber);
            return ResponseEntity.ok(ApiResponse.success(admission));
        } catch (RuntimeException e) {
            log.error("Admission not found: {}", admissionNumber, e);
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching admission", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch admission: " + e.getMessage()));
        }
    }

    @GetMapping("/patient/{patientId}")
    @Operation(summary = "Get patient's admission history", description = "Retrieve all admissions for a specific patient")
    public ResponseEntity<ApiResponse<List<AdmissionDTO>>> getPatientAdmissions(@PathVariable Long patientId) {
        log.info("GET /api/v1/admissions/patient/{}", patientId);

        try {
            List<AdmissionDTO> admissions = admissionService.getPatientAdmissions(patientId);
            return ResponseEntity.ok(ApiResponse.success(admissions));
        } catch (Exception e) {
            log.error("Error fetching patient admissions", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch patient admissions: " + e.getMessage()));
        }
    }

    @GetMapping("/active")
    @Operation(summary = "Get active admissions", description = "Retrieve all currently active admissions")
    public ResponseEntity<ApiResponse<List<AdmissionDTO>>> getActiveAdmissions(
            @RequestParam(required = false) Long wardId) {

        log.info("GET /api/v1/admissions/active - wardId: {}", wardId);

        try {
            List<AdmissionDTO> admissions = admissionService.getActiveAdmissions(wardId);
            return ResponseEntity.ok(ApiResponse.success(admissions));
        } catch (Exception e) {
            log.error("Error fetching active admissions", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch active admissions: " + e.getMessage()));
        }
    }

    @GetMapping("/search")
    @Operation(summary = "Search admissions", description = "Search admissions by patient name, UHID, or admission number")
    public ResponseEntity<ApiResponse<List<AdmissionDTO>>> searchAdmissions(@RequestParam String query) {
        log.info("GET /api/v1/admissions/search?query={}", query);

        try {
            List<AdmissionDTO> admissions = admissionService.searchAdmissions(query);
            return ResponseEntity.ok(ApiResponse.success(admissions));
        } catch (Exception e) {
            log.error("Error searching admissions", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to search admissions: " + e.getMessage()));
        }
    }
}
