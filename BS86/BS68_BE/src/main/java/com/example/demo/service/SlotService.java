package com.example.demo.service;

import com.example.demo.enums.DayType;
import com.example.demo.enums.TimeSlotStatus;
import com.example.demo.model.*;
import com.example.demo.repository.CourtRepository;
import com.example.demo.repository.CourtSlotRepository;
import com.example.demo.repository.SlotPriceOverrideRepository;
import com.example.demo.repository.TimeSlotTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SlotService {

    private final TimeSlotTemplateRepository templateRepo;
    private final CourtSlotRepository slotRepo;
    private final SlotPriceOverrideRepository overrideRepo;
    private final CourtRepository courtRepo;

    public void generateSlots(Court court, LocalDate date) {

        DayType dayType = date.getDayOfWeek().getValue() <= 5
                ? DayType.WEEKDAY
                : DayType.WEEKEND;

        TimeSlotTemplate template = templateRepo
                .findOneByCourtAndDayType(court, dayType)
                .orElseThrow(() ->
                        new RuntimeException("No template for " + dayType)
                );

        // lấy override 1 lần
        Map<LocalTime, Long> overrideMap =
                overrideRepo.findByCourtAndDate(court, date)
                        .stream()
                        .collect(Collectors.toMap(
                                SlotPriceOverride::getStartTime,
                                SlotPriceOverride::getOverridePrice
                        ));

        LocalTime current = template.getOpenTime();

        while (!current.plusMinutes(template.getSlotMinutes())
                .isAfter(template.getCloseTime())) {

            if (!slotRepo.existsByCourtAndSlotDateAndStartTime(
                    court, date, current)) {

                Long price = overrideMap.getOrDefault(
                        current,
                        template.getBasePrice()
                );

                CourtSlot slot = new CourtSlot();
                slot.setCourt(court);
                slot.setSlotDate(date);
                slot.setStartTime(current);
                slot.setEndTime(current.plusMinutes(template.getSlotMinutes()));
                slot.setPrice(price);
                slot.setStatus(TimeSlotStatus.AVAILABLE);

                slotRepo.save(slot);
            }

            current = current.plusMinutes(template.getSlotMinutes());
        }
    }







    @Transactional
    public void blockSlots(List<Long> slotIds, User owner) {
        for (Long id : slotIds) {
            CourtSlot slot = slotRepo.findById(id).orElseThrow();

            if (!slot.getCourt().getField().getOwner().getUser()
                    .getId().equals(owner.getId()))
                throw new RuntimeException("Not your court");

            if (slot.getStatus() == TimeSlotStatus.BOOKED)
                throw new RuntimeException("Slot already booked");

            slot.setStatus(TimeSlotStatus.BLOCKED);
            slotRepo.save(slot);
        }
    }

    @Transactional
    public void overridePrice(Long courtId,
                              LocalDate date,
                              List<LocalTime> times,
                              Long price,
                              User owner) {

        Court court = courtRepo.findById(courtId)
                .orElseThrow(() -> new RuntimeException("Court not found"));

        if (!court.getField().getOwner().getUser().getId().equals(owner.getId())) {
            throw new RuntimeException("Not your court");
        }

        overrideRepo.deleteByCourtAndDate(court, date);

        for (LocalTime t : times) {
            SlotPriceOverride o = new SlotPriceOverride();
            o.setCourt(court);
            o.setDate(date);
            o.setStartTime(t);
            o.setOverridePrice(price);
            overrideRepo.save(o);
        }
    }







}

