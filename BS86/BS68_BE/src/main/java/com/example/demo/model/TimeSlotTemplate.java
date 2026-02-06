package com.example.demo.model;

import com.example.demo.enums.DayType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
@Getter
@Setter
@Entity
public class TimeSlotTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Court court;

    @Enumerated(EnumType.STRING)
    private DayType dayType; // WEEKDAY / WEEKEND

    private LocalTime openTime;   // 06:00
    private LocalTime closeTime;  // 22:00

    private int slotMinutes;      // 15 / 30 / 60

    private Long basePrice;       // giá cho 1 slot
}

