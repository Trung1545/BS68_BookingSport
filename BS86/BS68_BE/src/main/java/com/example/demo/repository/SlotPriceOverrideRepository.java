package com.example.demo.repository;

import com.example.demo.model.Court;
import com.example.demo.model.SlotPriceOverride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SlotPriceOverrideRepository
        extends JpaRepository<SlotPriceOverride, Long> {

    List<SlotPriceOverride> findByCourtAndDate(Court court, LocalDate date);

    void deleteByCourtAndDate(Court court, LocalDate date);
}
