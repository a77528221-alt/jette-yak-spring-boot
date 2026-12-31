package com.app.schedule;

import java.time.LocalDateTime;

import org.hibernate.annotations.DynamicUpdate;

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

/** 매일 챙겨 먹는 영양제 */
@Entity
@DynamicUpdate // 바뀐 칸만 UPDATE. 동시에 다른 칸을 고친 내용을 덮어쓰지 않음
@Table(name = "routine_medications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RoutineMedication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long routineId;

    private Long userId;

    // 직접 입력한 영양제는 연결된 제품이 없을 수 있음
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_id")
    private Medication medication;

    private String supplementName;
    private String takeTime;
    private String notes;

    /** ACTIVE 복용 중, PAUSED 보관·중지, ENDED 끝남 */
    private String status;

    /** 등록 시각 (UTC) */
    private LocalDateTime createdAt;

    public RoutineMedication(Long userId, String supplementName, String takeTime, String notes,
            Medication medication, LocalDateTime createdAt) {
        this.userId = userId;
        this.supplementName = supplementName;
        this.takeTime = takeTime;
        this.notes = notes;
        this.medication = medication;
        this.status = "PAUSED";
        this.createdAt = createdAt;
    }

    /** 이미 다른 제품과 연결되어 있으면 그대로 둔다. */
    public void connectIfEmpty(Medication medication) {
        if (this.medication == null) this.medication = medication;
    }

    public void changeStatus(String status) {
        this.status = status;
    }

    public void changeNotes(String notes) {
        this.notes = notes;
    }
}
