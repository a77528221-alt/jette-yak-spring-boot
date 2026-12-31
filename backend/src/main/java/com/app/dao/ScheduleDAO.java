package com.app.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.app.dto.ScheduleAddDTO;
import com.app.dto.ScheduleDTO;
import com.app.schedule.CabinetMedication;
import com.app.schedule.CabinetMedicationRepository;
import com.app.schedule.Medication;
import com.app.schedule.MedicationRepository;
import com.app.schedule.RoutineMedication;
import com.app.schedule.RoutineMedicationRepository;
import com.app.schedule.Schedule;
import com.app.schedule.ScheduleRepository;

/**
 * 캘린더의 DB 작업. 일정·상비약·영양제는 JPA로 처리하고,
 * 처방전과 복용 상태를 함께 계산하는 SQL 3개는 MyBatis(schedule_mapper.xml)에 남겼다.
 *
 * 저장할 때 saveAndFlush를 쓰는 이유: JPA는 SQL을 모아 두었다가 나중에 보내는데,
 * 그 사이 같은 트랜잭션의 MyBatis가 조회하면 저장한 내용이 보이지 않기 때문이다.
 */
@Repository
public class ScheduleDAO {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter TIME_INPUT = DateTimeFormatter.ofPattern("H:mm[:ss]").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Autowired
    private SqlSessionTemplate sqlSession;
    @Autowired
    private ScheduleRepository schedules;
    @Autowired
    private MedicationRepository medications;
    @Autowired
    private CabinetMedicationRepository cabinets;
    @Autowired
    private RoutineMedicationRepository routines;

    // ---------- 일정 조회 ----------

    @Transactional(readOnly = true)
    public List<ScheduleDTO> selectDailySchedules(Long userId, String date) {
        LocalDateTime start = LocalDate.parse(date).atStartOfDay();
        return schedules.findBetween(userId, start, start.plusDays(1)).stream().map(ScheduleDAO::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ScheduleDTO selectScheduleById(Long scheduleId) {
        return schedules.findWithNames(scheduleId).map(schedule -> {
            ScheduleDTO dto = toDto(schedule);
            dto.setScheduledDate(schedule.getScheduledAt().toLocalDate().toString());
            return dto;
        }).orElse(null);
    }

    /** 같은 날 같은 시각(분)에 같은 약이 이미 있는지 확인 */
    @Transactional(readOnly = true)
    public boolean checkScheduleExists(Long userId, String scheduledDate, String scheduledTime, Long routineId, Long cabinetId, String medicationId) {
        LocalDateTime minute = dateTime(scheduledDate, scheduledTime).truncatedTo(ChronoUnit.MINUTES);
        return schedules.findBetween(userId, minute, minute.plusMinutes(1)).stream().anyMatch(schedule -> {
            if (routineId != null) return schedule.getRoutine() != null && routineId.equals(schedule.getRoutine().getRoutineId());
            if (cabinetId != null) return schedule.getCabinet() != null && cabinetId.equals(schedule.getCabinet().getCabinetId());
            if (medicationId != null) return schedule.getMedication() != null && medicationId.equals(schedule.getMedication().getMedicationId());
            return true;
        });
    }

    public int countSchedulesByRoutineId(Long userId, Long routineId) {
        return schedules.countByUserIdAndRoutineRoutineId(userId, routineId);
    }

    public int countSchedulesByCabinetId(Long userId, Long cabinetId) {
        return schedules.countByUserIdAndCabinetCabinetId(userId, cabinetId);
    }

    // ---------- 일정 저장·수정 ----------

    @Transactional
    public int insertSchedule(ScheduleAddDTO dto) {
        Schedule schedule = new Schedule(dto.getUserId(), dateTime(dto.getScheduledDate(), dto.getScheduledTime()), dto.getAlarmEnabled());
        schedule.connect(medication(dto.getMedicationId()), dto.getPrescriptionId(),
                dto.getCabinetId() == null ? null : cabinets.getReferenceById(dto.getCabinetId()),
                dto.getRoutineId() == null ? null : routines.getReferenceById(dto.getRoutineId()));
        dto.setScheduleId(schedules.saveAndFlush(schedule).getScheduleId());
        return 1;
    }

    /** 처방전에서 계산해 보여주던 일정을 체크하거나 시각을 바꾸면 실제 일정으로 저장 */
    @Transactional
    public int insertPrescriptionSchedule(Map<String, Object> params) {
        Schedule schedule = prescriptionSchedule(params, "newTime", (Integer) params.get("alarmEnabled"));
        if (Integer.valueOf(1).equals(params.get("isTaken"))) schedule.take(koreaNow());
        params.put("scheduleId", schedules.saveAndFlush(schedule).getScheduleId());
        return 1;
    }

    /** 처방전에서 계산해 보여주던 일정 하나를 취소. 취소 표시를 저장해 다시 나타나지 않게 함 */
    @Transactional
    public int insertCancelledPrescriptionSchedule(Map<String, Object> params) {
        Schedule schedule = prescriptionSchedule(params, "scheduledTime", null);
        schedule.cancel();
        schedules.saveAndFlush(schedule);
        return 1;
    }

    private Schedule prescriptionSchedule(Map<String, Object> params, String timeKey, Integer alarmEnabled) {
        Schedule schedule = new Schedule((Long) params.get("userId"),
                dateTime((String) params.get("scheduledDate"), (String) params.get(timeKey)), alarmEnabled);
        schedule.connect(medication((String) params.get("medicationId")), (Long) params.get("prescriptionId"), null, null);
        return schedule;
    }

    // 아래 세 메서드는 UPDATE 문이 없다. 조회한 일정의 값을 바꾸면 JPA가 달라진 점을 찾아 UPDATE를 보낸다 (변경 감지)

    @Transactional
    public int updateTakenStatus(Long scheduleId, boolean isTaken) {
        return schedules.findById(scheduleId).map(schedule -> {
            schedule.take(isTaken ? koreaNow() : null);
            schedules.flush();
            return 1;
        }).orElse(0);
    }

    @Transactional
    public int updateAlarmTime(Long scheduleId, String newTime, boolean alarmEnabled) {
        return schedules.findById(scheduleId).map(schedule -> {
            schedule.changeAlarm(time(newTime), alarmEnabled);
            schedules.flush();
            return 1;
        }).orElse(0);
    }

    @Transactional
    public int cancelPrescriptionSchedule(Long scheduleId) {
        return schedules.findById(scheduleId).filter(Schedule::cancel).map(schedule -> {
            schedules.flush();
            return 1;
        }).orElse(0);
    }

    // ---------- 일정 삭제 ----------

    public int deleteSchedule(Long scheduleId) {
        return schedules.deleteOne(scheduleId);
    }

    public int deleteSchedulesByPrescriptionId(Long prescriptionId) {
        return schedules.deleteByPrescription(prescriptionId);
    }

    public int deleteSchedulesByCabinetId(Long userId, Long cabinetId) {
        return schedules.deleteByCabinet(userId, cabinetId);
    }

    public int deleteSchedulesByRoutineId(Long userId, Long routineId) {
        return schedules.deleteByRoutine(userId, routineId);
    }

    // ---------- 의약품 ----------

    public List<Map<String, Object>> searchMedications(String keyword) {
        return medications.search(keyword, Limit.of(15)).stream().map(medication -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("medicationId", medication.getMedicationId());
            row.put("itemName", medication.getItemName());
            if (medication.getEntpName() != null) row.put("entpName", medication.getEntpName());
            return row;
        }).toList();
    }

    public boolean checkMedicationExists(String medicationId) {
        if (medicationId == null || medicationId.trim().isEmpty()) {
            return false;
        }
        return medications.existsById(medicationId.trim());
    }

    // ---------- 상비약 보관함 ----------

    @Transactional
    public Long findOrCreateCabinetId(Long userId, String medicationId) {
        return cabinets.findFirstByUserIdAndMedicationMedicationId(userId, medicationId)
                .orElseGet(() -> cabinets.saveAndFlush(new CabinetMedication(userId, medication(medicationId), utcNow())))
                .getCabinetId();
    }

    public String findMedicationIdByCabinetId(Long userId, Long cabinetId) {
        if (userId == null || cabinetId == null) return null;
        return cabinets.findMedicationId(userId, cabinetId).orElse(null);
    }

    public int deleteCabinetMedication(Long userId, Long cabinetId) {
        return cabinets.deleteOwned(userId, cabinetId);
    }

    // ---------- 영양제 ----------

    @Transactional
    public Long findOrCreateRoutineId(Long userId, String supplementName, String takeTime, String notes, String medicationId) {
        Medication medication = medicationId == null || medicationId.isBlank() ? null : medication(medicationId.trim());
        RoutineMedication routine = routines.findFirstByUserIdAndSupplementName(userId, supplementName).orElse(null);
        if (routine == null) {
            routine = new RoutineMedication(userId, supplementName,
                    takeTime != null && !takeTime.isBlank() ? takeTime.trim() : null,
                    notes != null && !notes.isBlank() ? notes.trim() : "보관 등록", medication, utcNow());
        } else if (medication != null) {
            // 직접 입력했던 영양제도 나중에 검색해서 고르면 제품과 연결
            routine.connectIfEmpty(medication);
        }
        return routines.saveAndFlush(routine).getRoutineId();
    }

    public Long findOrCreateRoutineId(Long userId, String supplementName, String takeTime, String notes) {
        return findOrCreateRoutineId(userId, supplementName, takeTime, notes, null);
    }

    public Long findOrCreateRoutineId(Long userId, String supplementName, String takeTime) {
        return findOrCreateRoutineId(userId, supplementName, takeTime, "보관 등록", null);
    }

    @Transactional
    public int updateRoutineStatus(Long routineId, String status) {
        return routines.findById(routineId).map(routine -> {
            routine.changeStatus(status);
            routines.flush();
            return 1;
        }).orElse(0);
    }

    @Transactional
    public int updateRoutineNotes(Long routineId, String notes) {
        return routines.findById(routineId).map(routine -> {
            routine.changeNotes(notes);
            routines.flush();
            return 1;
        }).orElse(0);
    }

    public int deleteRoutineMedication(Long userId, Long routineId) {
        return routines.deleteOwned(userId, routineId);
    }

    // ---------- MyBatis로 남긴 SQL ----------

    public List<Map<String, Object>> selectMonthlyScheduleSummary(Long userId, String yearMonth) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("yearMonth", yearMonth);
        return sqlSession.selectList("schedule.selectMonthlyScheduleSummary", params);
    }

    public List<Long> selectInactivePrescriptionItemIds(Long userId) {
        return sqlSession.selectList("schedule.selectInactivePrescriptionItemIds", userId);
    }

    public int pausePrescriptionItems(Long userId, Long prescriptionId) {
        return sqlSession.update("schedule.pausePrescriptionItems",
                Map.of("userId", userId, "prescriptionId", prescriptionId));
    }

    // ---------- 변환 ----------

    private static ScheduleDTO toDto(Schedule schedule) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setScheduleId(schedule.getScheduleId());
        dto.setUserId(schedule.getUserId());
        dto.setPrescriptionId(schedule.getPrescriptionId());
        if (schedule.getMedication() != null) dto.setMedicationId(schedule.getMedication().getMedicationId());
        if (schedule.getCabinet() != null) dto.setCabinetId(schedule.getCabinet().getCabinetId());
        if (schedule.getRoutine() != null) dto.setRoutineId(schedule.getRoutine().getRoutineId());
        dto.setName(schedule.displayName());
        dto.setType(schedule.type());
        dto.setTime(schedule.getScheduledAt().format(TIME));
        if (schedule.getTakenAt() != null) dto.setTakenAt(schedule.getTakenAt().format(DATE_TIME));
        dto.setAlarmEnabled(schedule.isAlarmOn());
        dto.setIsCancelled(schedule.isCancelled());
        return dto;
    }

    /** 약 번호만 연결하면 되므로 약 정보를 조회하지 않는 참조 객체를 사용 */
    private Medication medication(String medicationId) {
        return medicationId == null ? null : medications.getReferenceById(medicationId);
    }

    private static LocalDateTime dateTime(String date, String time) {
        return LocalDate.parse(date).atTime(time(time));
    }

    private static LocalTime time(String value) {
        try {
            return LocalTime.parse(value == null ? "" : value.trim(), TIME_INPUT);
        } catch (DateTimeParseException invalid) {
            throw new IllegalArgumentException("시간을 확인해 주세요.");
        }
    }

    private static LocalDateTime koreaNow() {
        return LocalDateTime.now(KOREA).truncatedTo(ChronoUnit.SECONDS);
    }

    private static LocalDateTime utcNow() {
        return LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS);
    }
}
