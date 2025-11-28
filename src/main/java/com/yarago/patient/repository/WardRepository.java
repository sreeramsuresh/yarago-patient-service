package com.yarago.patient.repository;

import com.yarago.patient.entity.Ward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WardRepository extends JpaRepository<Ward, Long> {

    Optional<Ward> findByWardIdAndDeletedFalse(String wardId);

    List<Ward> findByDeletedFalse();

    List<Ward> findByIsActiveAndDeletedFalse(Boolean isActive);

    List<Ward> findByWardTypeAndDeletedFalse(Ward.WardType wardType);

    List<Ward> findByBranchIdAndDeletedFalse(String branchId);

    List<Ward> findByIsActiveAndWardTypeAndDeletedFalse(Boolean isActive, Ward.WardType wardType);

    List<Ward> findByIsActiveAndBranchIdAndDeletedFalse(Boolean isActive, String branchId);

    @Query("SELECT w FROM Ward w WHERE w.deleted = false AND w.availableBeds > 0 ORDER BY w.availableBeds DESC")
    List<Ward> findWardsWithAvailableBeds();

    boolean existsByWardIdAndDeletedFalse(String wardId);
}
