package com.app.schedule;

import org.hibernate.annotations.Immutable;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 의약품 중 캘린더에 필요한 값만 읽는다. 저장과 수정은 MyBatis의 medication_mapper가 맡는다. */
@Entity
@Immutable
@Table(name = "medications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Medication {

    @Id
    private String medicationId;
    private String itemName;
    private String entpName;
}
