package com.yarago.patient.dto;

import com.yarago.patient.entity.Ward;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WardDTO {
    private String id;
    private String wardId;
    private String wardName;
    private String wardType;
    private Integer floorNumber;
    private Integer totalBeds;
    private Integer availableBeds;
    private Integer occupiedBeds;
    private String description;
    private List<String> facilities;
    private String nursingStationPhone;
    private Boolean isActive;
    private String branchId;
    private String createdAt;
    private String updatedAt;
}
