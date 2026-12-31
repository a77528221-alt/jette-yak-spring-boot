package com.app.schedule;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface RoutineMedicationRepository extends JpaRepository<RoutineMedication, Long> {

    Optional<RoutineMedication> findFirstByUserIdAndSupplementName(Long userId, String supplementName);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM RoutineMedication r WHERE r.routineId = :routineId AND r.userId = :userId")
    int deleteOwned(@Param("userId") Long userId, @Param("routineId") Long routineId);
}
