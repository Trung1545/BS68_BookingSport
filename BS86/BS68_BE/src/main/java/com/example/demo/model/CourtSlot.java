package com.example.demo.model;

import com.example.demo.enums.TimeSlotStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@Entity
public class CourtSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Court court;

    private LocalDate slotDate;

    private LocalTime startTime;
    private LocalTime endTime;

    private Long price;

    @Enumerated(EnumType.STRING)
    private TimeSlotStatus status;
}

