package com.example.demo.repository;

import com.example.demo.enums.DayType;
import com.example.demo.model.Court;
import com.example.demo.model.TimeSlotTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TimeSlotTemplateRepository
        extends JpaRepository<TimeSlotTemplate, Long> {

    Optional<TimeSlotTemplate> findOneByCourtAndDayType(
            Court court,
            DayType dayType
    );

    void deleteByCourtAndDayType(
            Court court,
            DayType dayType
    );
}


