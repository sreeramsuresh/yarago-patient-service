package com.yarago.patient.controller;

import com.yarago.common.dto.ApiResponse;
import com.yarago.patient.dto.WardDTO;
import com.yarago.patient.service.WardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Ward Management
 */
@RestController
@RequestMapping("/api/v1/wards")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Ward Management", description = "APIs for IPD ward management")
public class WardController {

    private final WardService wardService;

    @GetMapping
    @Operation(summary = "Get all wards", description = "Retrieve all wards with optional filters")
    public ResponseEntity<ApiResponse<List<WardDTO>>> getAllWards(
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) String wardType,
            @RequestParam(required = false) String branchId) {

        log.info("GET /api/v1/wards - isActive: {}, wardType: {}, branchId: {}", isActive, wardType, branchId);

        try {
            List<WardDTO> wards = wardService.getAllWards(isActive, wardType, branchId);
            return ResponseEntity.ok(ApiResponse.success(wards));
        } catch (Exception e) {
            log.error("Error fetching wards", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch wards: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get ward by ID", description = "Retrieve ward details by ID")
    public ResponseEntity<ApiResponse<WardDTO>> getWardById(@PathVariable Long id) {
        log.info("GET /api/v1/wards/{}", id);

        try {
            WardDTO ward = wardService.getWardById(id);
            return ResponseEntity.ok(ApiResponse.success(ward));
        } catch (RuntimeException e) {
            log.error("Ward not found: {}", id, e);
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching ward", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch ward: " + e.getMessage()));
        }
    }

    @GetMapping("/available")
    @Operation(summary = "Get wards with available beds", description = "Retrieve wards that have at least one available bed")
    public ResponseEntity<ApiResponse<List<WardDTO>>> getWardsWithAvailableBeds() {
        log.info("GET /api/v1/wards/available");

        try {
            List<WardDTO> wards = wardService.getWardsWithAvailableBeds();
            return ResponseEntity.ok(ApiResponse.success(wards));
        } catch (Exception e) {
            log.error("Error fetching wards with available beds", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch wards: " + e.getMessage()));
        }
    }
}
