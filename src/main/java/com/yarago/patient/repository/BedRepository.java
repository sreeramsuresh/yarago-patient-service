package com.yarago.patient.repository;

import com.yarago.patient.entity.Bed;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BedRepository extends JpaRepository<Bed, Long> {

    Optional<Bed> findByBedIdAndDeletedFalse(String bedId);

    List<Bed> findByDeletedFalse();

    List<Bed> findByWardIdAndDeletedFalse(Long wardId);

    List<Bed> findByStatusAndDeletedFalse(Bed.BedStatus status);

    List<Bed> findByBedTypeAndDeletedFalse(Bed.BedType bedType);

    List<Bed> findByIsActiveAndDeletedFalse(Boolean isActive);

    List<Bed> findByWardIdAndStatusAndDeletedFalse(Long wardId, Bed.BedStatus status);

    List<Bed> findByWardIdAndIsActiveAndDeletedFalse(Long wardId, Boolean isActive);

    List<Bed> findByStatusAndIsActiveAndDeletedFalse(Bed.BedStatus status, Boolean isActive);

    Optional<Bed> findByCurrentPatientIdAndDeletedFalse(Long patientId);

    Optional<Bed> findByCurrentAdmissionIdAndDeletedFalse(Long admissionId);

    @Query("SELECT b FROM Bed b WHERE b.deleted = false AND b.isActive = true AND b.status = 'AVAILABLE' ORDER BY b.wardId, b.bedNumber")
    List<Bed> findAllAvailableBeds();

    @Query("SELECT b FROM Bed b WHERE b.deleted = false AND b.isActive = true AND b.wardId = :wardId AND b.status = 'AVAILABLE' ORDER BY b.bedNumber")
    List<Bed> findAvailableBedsByWard(Long wardId);

    @Query("SELECT b FROM Bed b WHERE b.deleted = false AND b.isActive = true AND b.bedType = :bedType AND b.status = 'AVAILABLE' ORDER BY b.wardId, b.bedNumber")
    List<Bed> findAvailableBedsByType(Bed.BedType bedType);

    boolean existsByBedIdAndDeletedFalse(String bedId);

    long countByWardIdAndDeletedFalse(Long wardId);

    long countByWardIdAndStatusAndDeletedFalse(Long wardId, Bed.BedStatus status);
}
