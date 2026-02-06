package com.example.demo.dto.request;

import com.example.demo.enums.DayType;
import lombok.Data;
import lombok.Getter;

import java.time.LocalTime;

@Data
public class AddTimeSlotTemplateRequest {

    private DayType dayType;

    private LocalTime openTime;     // 06:00
    private LocalTime closeTime;    // 22:00

    private int slotMinutes;        // 15 / 30 / 60
    private Long basePrice;         // giá mặc định
}


