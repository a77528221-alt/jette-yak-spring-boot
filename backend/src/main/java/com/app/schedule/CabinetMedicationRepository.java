package com.app.schedule;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface CabinetMedicationRepository extends JpaRepository<CabinetMedication, Long> {

    Optional<CabinetMedication> findFirstByUserIdAndMedicationMedicationId(Long userId, String medicationId);

    @Query("SELECT c.medication.medicationId FROM CabinetMedication c WHERE c.cabinetId = :cabinetId AND c.userId = :userId")
    Optional<String> findMedicationId(@Param("userId") Long userId, @Param("cabinetId") Long cabinetId);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM CabinetMedication c WHERE c.cabinetId = :cabinetId AND c.userId = :userId")
    int deleteOwned(@Param("userId") Long userId, @Param("cabinetId") Long cabinetId);
}
