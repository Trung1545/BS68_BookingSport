package com.example.demo.model;

import com.example.demo.enums.DayType;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter
@Setter
@Table(
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"court_id", "date", "start_time"}
        )
)
public class SlotPriceOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Court court;

    private LocalDate date;

    private LocalTime startTime;

    private Long overridePrice;
}



