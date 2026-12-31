package com.app.schedule;

import java.util.List;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicationRepository extends JpaRepository<Medication, String> {

    @Query("SELECT m FROM Medication m WHERE m.itemName LIKE CONCAT('%', :keyword, '%')")
    List<Medication> search(@Param("keyword") String keyword, Limit limit);
}
