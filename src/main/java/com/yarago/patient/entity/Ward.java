package com.yarago.patient.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Ward entity representing an IPD ward/department
 */
@Entity
@Table(name = "wards", indexes = {
        @Index(name = "idx_ward_id", columnList = "ward_id", unique = true),
        @Index(name = "idx_ward_name", columnList = "ward_name"),
        @Index(name = "idx_ward_type", columnList = "ward_type"),
        @Index(name = "idx_ward_is_active", columnList = "is_active"),
        @Index(name = "idx_ward_branch_id", columnList = "branch_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Ward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ward_id", nullable = false, unique = true, length = 50)
    private String wardId;

    @Column(name = "ward_name", nullable = false, length = 100)
    private String wardName;

    @Enumerated(EnumType.STRING)
    @Column(name = "ward_type", nullable = false, length = 20)
    private WardType wardType;

    @Column(name = "floor_number", nullable = false)
    private Integer floorNumber;

    @Column(name = "total_beds", nullable = false)
    private Integer totalBeds = 0;

    @Column(name = "available_beds", nullable = false)
    private Integer availableBeds = 0;

    @Column(name = "occupied_beds", nullable = false)
    private Integer occupiedBeds = 0;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "facilities", columnDefinition = "TEXT[]")
    private String[] facilities;

    @Column(name = "nursing_station_phone", length = 20)
    private String nursingStationPhone;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "branch_id", nullable = false, length = 50)
    private String branchId;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", length = 100)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "deleted", nullable = false)
    private Boolean deleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public enum WardType {
        GENERAL,
        PRIVATE,
        ICU,
        SEMI_PRIVATE
    }
}
