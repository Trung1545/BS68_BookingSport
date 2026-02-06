package com.example.demo.repository;

import com.example.demo.model.Court;
import com.example.demo.model.CourtSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface CourtSlotRepository extends JpaRepository<CourtSlot, Long> {
    boolean existsByCourtAndSlotDateAndStartTime(
            Court court, LocalDate date, LocalTime startTime
    );

    List<CourtSlot> findByCourtAndSlotDate(Court court, LocalDate date);
}
