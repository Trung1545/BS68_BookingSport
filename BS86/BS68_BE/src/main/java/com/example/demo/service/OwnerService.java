package com.example.demo.service;

import com.example.demo.dto.request.AddFieldRequest;
import com.example.demo.dto.request.AddTimeSlotTemplateRequest;
import com.example.demo.enums.*;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class OwnerService {

    private final FieldRepository fieldRepo;
    private final CourtRepository courtRepo;
    private final OwnerProfileRepository ownerRepo;
    private final FieldVerificationRepository fieldVerRepo;
    private final TimeSlotTemplateRepository templateRepo;

    // ================= ADD COURTS =================
    @Transactional
    public void addCourts(Long fieldId, int from, int to, User owner) {

        if (owner.getStatus() != UserStatus.ACTIVE)
            throw new RuntimeException("Owner is not active");

        Field field = fieldRepo.findById(fieldId)
                .orElseThrow(() -> new RuntimeException("Field not found"));

        if (field.getStatus() != FieldStatus.ACTIVE)
            throw new RuntimeException("Field is not active");

        if (!field.getOwner().getUser().getId().equals(owner.getId()))
            throw new RuntimeException("Not your field");

        if (from <= 0 || to < from)
            throw new RuntimeException("Invalid court range");

        for (int i = from; i <= to; i++) {
            if (courtRepo.existsByFieldAndCourtNumber(field, i)) continue;

            Court court = new Court();
            court.setField(field);
            court.setCourtNumber(i);
            court.setStatus(CourtStatus.ACTIVE);

            courtRepo.save(court);
        }
    }

    // ================= ADD FIELD =================
    @Transactional
    public void addNewField(User user, AddFieldRequest req) {

        if (user.getStatus() != UserStatus.ACTIVE)
            throw new RuntimeException("Account is not active");

        boolean isOwner = user.getRoles().stream()
                .anyMatch(r -> r.getRole() == Role.OWNER);

        if (!isOwner)
            throw new RuntimeException("You are not an owner");

        OwnerProfile owner = ownerRepo.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Owner profile not found"));

        if (owner.getVerification().getStatus() != VerificationStatus.APPROVED)
            throw new RuntimeException("Owner not approved");

        if (req.getLatitude() == null || req.getLongitude() == null) {
            throw new RuntimeException("You must choose location on map");
        }
        double lat = req.getLatitude();
        double lng = req.getLongitude();
        if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
            throw new RuntimeException("Invalid coordinates");
        }

        Field field = new Field();
        field.setOwner(owner);
        field.setName(req.getFieldName());
        field.setAddress(req.getAddress());
        field.setSportType(req.getSportType());
        field.setLatitude(req.getLatitude());
        field.setLongitude(req.getLongitude());
        field.setStatus(FieldStatus.ACTIVE);
        fieldRepo.save(field);

        FieldVerification fv = new FieldVerification();
        fv.setField(field);
        fv.setLandCertificateUrl(req.getLandCertificateUrl());
        fv.setFieldImagesUrl(req.getFieldImagesUrl());
        fv.setStatus(VerificationStatus.PENDING);

        fieldVerRepo.save(fv);
    }

    // ================= ADD TEMPLATE =================
    @Transactional
    public void addTemplate(Long courtId,
                            AddTimeSlotTemplateRequest req,
                            String email) {

        Court court = courtRepo.findById(courtId)
                .orElseThrow(() -> new RuntimeException("Court not found"));

        if (!court.getField().getOwner().getUser().getEmail().equals(email))
            throw new RuntimeException("Not your court");

        // 1. Xóa template cũ
        templateRepo.deleteByCourtAndDayType(court, req.getDayType());

        // 2. Lưu template mới (CHỈ 1 RECORD)
        TimeSlotTemplate t = new TimeSlotTemplate();
        t.setCourt(court);
        t.setDayType(req.getDayType());
        t.setOpenTime(req.getOpenTime());
        t.setCloseTime(req.getCloseTime());
        t.setSlotMinutes(req.getSlotMinutes());
        t.setBasePrice(req.getBasePrice());

        templateRepo.save(t);
    }




}








