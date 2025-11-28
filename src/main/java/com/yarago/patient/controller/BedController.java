package com.yarago.patient.controller;

import com.yarago.common.dto.ApiResponse;
import com.yarago.patient.dto.BedDTO;
import com.yarago.patient.service.BedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Bed Management
 */
@RestController
@RequestMapping("/api/v1/beds")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Bed Management", description = "APIs for IPD bed management")
public class BedController {

    private final BedService bedService;

    @GetMapping
    @Operation(summary = "Get all beds", description = "Retrieve all beds with optional filters")
    public ResponseEntity<ApiResponse<List<BedDTO>>> getAllBeds(
            @RequestParam(required = false) Long wardId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String bedType,
            @RequestParam(required = false) Boolean isActive) {

        log.info("GET /api/v1/beds - wardId: {}, status: {}, bedType: {}, isActive: {}",
                wardId, status, bedType, isActive);

        try {
            List<BedDTO> beds = bedService.getAllBeds(wardId, status, bedType, isActive);
            return ResponseEntity.ok(ApiResponse.success(beds));
        } catch (Exception e) {
            log.error("Error fetching beds", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch beds: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get bed by ID", description = "Retrieve bed details by ID")
    public ResponseEntity<ApiResponse<BedDTO>> getBedById(@PathVariable Long id) {
        log.info("GET /api/v1/beds/{}", id);

        try {
            BedDTO bed = bedService.getBedById(id);
            return ResponseEntity.ok(ApiResponse.success(bed));
        } catch (RuntimeException e) {
            log.error("Bed not found: {}", id, e);
            return ResponseEntity.status(404)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching bed", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch bed: " + e.getMessage()));
        }
    }

    @GetMapping("/available")
    @Operation(summary = "Get available beds", description = "Retrieve all available beds with optional filters")
    public ResponseEntity<ApiResponse<List<BedDTO>>> getAvailableBeds(
            @RequestParam(required = false) Long wardId,
            @RequestParam(required = false) String bedType) {

        log.info("GET /api/v1/beds/available - wardId: {}, bedType: {}", wardId, bedType);

        try {
            List<BedDTO> beds = bedService.getAvailableBeds(wardId, bedType);
            return ResponseEntity.ok(ApiResponse.success(beds));
        } catch (Exception e) {
            log.error("Error fetching available beds", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("Failed to fetch available beds: " + e.getMessage()));
        }
    }
}
