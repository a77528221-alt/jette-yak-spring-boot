package com.app.schedule;

import java.time.LocalDateTime;
import java.time.LocalTime;

import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 복약 일정 한 건. schedules 테이블의 한 줄과 같다. */
@Entity
@DynamicUpdate // 바뀐 칸만 UPDATE. 동시에 다른 칸을 고친 내용을 덮어쓰지 않음
@Table(name = "schedules")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Schedule {

    /** alarm_enabled 값: 1 켜짐, 0 꺼짐, -1 취소한 일정 */
    private static final int ALARM_ON = 1;
    private static final int ALARM_OFF = 0;
    private static final int CANCELLED = -1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long scheduleId;

    private Long userId;

    // 처방전 기능은 아직 MyBatis를 쓰므로 번호만 저장
    private Long prescriptionId;

    // LAZY: 약 정보가 필요할 때만 조회
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_id")
    private Medication medication;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cabinet_id")
    private CabinetMedication cabinet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "routine_id")
    private RoutineMedication routine;

    /** 먹을 시각 (한국 시각) */
    private LocalDateTime scheduledAt;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    private Integer alarmEnabled;

    /** 먹은 시각 (한국 시각). 비어 있으면 아직 안 먹음 */
    private LocalDateTime takenAt;

    public Schedule(Long userId, LocalDateTime scheduledAt, Integer alarmEnabled) {
        this.userId = userId;
        this.scheduledAt = scheduledAt;
        this.alarmEnabled = alarmEnabled != null ? alarmEnabled : ALARM_ON;
    }

    /** 이 일정이 어떤 약에서 나왔는지 연결. 해당 없는 값은 null */
    public void connect(Medication medication, Long prescriptionId, CabinetMedication cabinet, RoutineMedication routine) {
        this.medication = medication;
        this.prescriptionId = prescriptionId;
        this.cabinet = cabinet;
        this.routine = routine;
    }

    /** 복용 체크. null을 넣으면 체크 해제 */
    public void take(LocalDateTime takenAt) {
        this.takenAt = takenAt;
    }

    /** 날짜는 그대로 두고 시각과 알림만 변경 */
    public void changeAlarm(LocalTime time, boolean enabled) {
        this.scheduledAt = scheduledAt.toLocalDate().atTime(time);
        this.alarmEnabled = enabled ? ALARM_ON : ALARM_OFF;
    }

    /** 처방 일정은 지우지 않고 취소 표시만 남긴다. 지우면 처방전에서 다시 계산되어 나타나기 때문 */
    public boolean cancel() {
        if (prescriptionId == null) return false;
        this.alarmEnabled = CANCELLED;
        this.takenAt = null;
        return true;
    }

    public boolean isCancelled() {
        return alarmEnabled != null && alarmEnabled == CANCELLED;
    }

    public boolean isAlarmOn() {
        return alarmEnabled == null || alarmEnabled != ALARM_OFF;
    }

    public String type() {
        if (prescriptionId != null) return "prescription";
        if (routine != null) return "supplement";
        return cabinet != null ? "regular" : "prescription";
    }

    public String displayName() {
        if (medication != null && medication.getItemName() != null) return medication.getItemName();
        if (routine != null && routine.getSupplementName() != null) return routine.getSupplementName();
        return "약품";
    }
}
