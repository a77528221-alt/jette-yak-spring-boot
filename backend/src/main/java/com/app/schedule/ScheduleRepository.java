package com.app.schedule;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

/** save, findById 같은 기본 기능은 JpaRepository가 만들어 준다. */
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    // JOIN FETCH: 약 이름까지 한 번에 조회. 없으면 일정 수만큼 SQL이 더 나간다 (N+1 문제)
    @Query("""
            SELECT s FROM Schedule s
            LEFT JOIN FETCH s.medication
            LEFT JOIN FETCH s.routine
            WHERE s.userId = :userId AND s.scheduledAt >= :start AND s.scheduledAt < :end
            ORDER BY s.scheduledAt
            """)
    List<Schedule> findBetween(@Param("userId") Long userId,
            @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("""
            SELECT s FROM Schedule s
            LEFT JOIN FETCH s.medication
            LEFT JOIN FETCH s.routine
            WHERE s.scheduleId = :scheduleId
            """)
    Optional<Schedule> findWithNames(@Param("scheduleId") Long scheduleId);

    // 메서드 이름만으로 SQL이 만들어진다.
    int countByUserIdAndRoutineRoutineId(Long userId, Long routineId);

    int countByUserIdAndCabinetCabinetId(Long userId, Long cabinetId);

    // 여러 건은 하나씩 불러와 지우지 않고 DELETE 한 번으로 처리
    // flush: 밀린 저장을 먼저 실행, clear: 지운 일정이 JPA 메모리에 남지 않게 비움
    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Schedule s WHERE s.scheduleId = :scheduleId")
    int deleteOne(@Param("scheduleId") Long scheduleId);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Schedule s WHERE s.prescriptionId = :prescriptionId")
    int deleteByPrescription(@Param("prescriptionId") Long prescriptionId);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Schedule s WHERE s.userId = :userId AND s.cabinet.cabinetId = :cabinetId")
    int deleteByCabinet(@Param("userId") Long userId, @Param("cabinetId") Long cabinetId);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM Schedule s WHERE s.userId = :userId AND s.routine.routineId = :routineId")
    int deleteByRoutine(@Param("userId") Long userId, @Param("routineId") Long routineId);
}
