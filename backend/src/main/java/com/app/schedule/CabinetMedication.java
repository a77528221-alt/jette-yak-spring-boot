package com.app.schedule;

import java.time.LocalDateTime;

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

/** 보관함에 넣어 둔 상비약 */
@Entity
@Table(name = "cabinet_medications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CabinetMedication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cabinetId;

    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_id")
    private Medication medication;

    /** 등록 시각 (UTC) */
    private LocalDateTime createdAt;

    public CabinetMedication(Long userId, Medication medication, LocalDateTime createdAt) {
        this.userId = userId;
        this.medication = medication;
        this.createdAt = createdAt;
    }
}
