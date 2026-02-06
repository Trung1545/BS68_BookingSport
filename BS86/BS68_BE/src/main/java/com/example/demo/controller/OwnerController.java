package com.example.demo.controller;

import com.example.demo.dto.request.AddFieldRequest;
import com.example.demo.dto.request.AddTimeSlotTemplateRequest;
import com.example.demo.dto.request.GenerateSlotRequest;
import com.example.demo.dto.request.OverridePriceRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.model.Court;
import com.example.demo.model.TimeSlotTemplate;
import com.example.demo.model.User;
import com.example.demo.repository.CourtRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.OwnerService;
import com.example.demo.service.SlotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerService ownerService;
    private final SlotService slotService;
    private final CourtRepository courtRepo;
    private final UserRepository userRepo;

    // ================= ADD COURTS =================
    @PreAuthorize("hasAuthority('OWNER')")
    @PostMapping("/fields/{fieldId}/courts")
    public ResponseEntity<ApiResponse> addCourts(
            @PathVariable Long fieldId,
            @RequestParam int from,
            @RequestParam int to,
            Authentication auth
    ) {
        User owner = userRepo.findByEmail(auth.getName()).orElseThrow();

        ownerService.addCourts(fieldId, from, to, owner);

        return ResponseEntity.ok(
                new ApiResponse("Courts added successfully", null)
        );
    }

    // ================= ADD FIELD =================
    @PreAuthorize("hasAuthority('OWNER')")
    @PostMapping("/fields")
    public ResponseEntity<ApiResponse> addField(
            @RequestBody AddFieldRequest req,
            Authentication auth
    ) {
        User user = userRepo.findByEmail(auth.getName()).orElseThrow();
        ownerService.addNewField(user, req);

        return ResponseEntity.ok(
                new ApiResponse("Field submitted. Waiting for approval", null)
        );
    }

    // ADD TEMPLATE
    @PreAuthorize("hasAuthority('OWNER')")
    @PostMapping("/courts/{courtId}/price-template")
    public ApiResponse addTemplate(
            @PathVariable Long courtId,
            @RequestBody AddTimeSlotTemplateRequest req,
            Authentication auth
    ) {
        ownerService.addTemplate(courtId, req, auth.getName());
        return new ApiResponse("Template added", null);
    }

    // GENERATE SLOT
    @PostMapping("/courts/{courtId}/generate-slots")
    public ApiResponse generate(
            @PathVariable Long courtId,
            @RequestParam String date
    ) {
        Court court = courtRepo.findById(courtId).orElseThrow();
        slotService.generateSlots(court, LocalDate.parse(date));
        return new ApiResponse("Slots generated", null);
    }

    // BLOCK SLOT
    @PreAuthorize("hasAuthority('OWNER')")
    @PostMapping("/slots/block")
    public ApiResponse block(
            @RequestBody List<Long> slotIds,
            Authentication auth
    ) {
        User owner = userRepo.findByEmail(auth.getName()).orElseThrow();
        slotService.blockSlots(slotIds, owner);
        return new ApiResponse("Slots blocked", null);
    }

    @PreAuthorize("hasAuthority('OWNER')")
    @PostMapping("/courts/{courtId}/override-price")
    public ResponseEntity<ApiResponse> overridePrice(
            @PathVariable Long courtId,
            @RequestBody OverridePriceRequest req,
            Authentication auth
    ) {
        User owner = userRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        slotService.overridePrice(
                courtId,
                req.getDate(),
                req.getTimes(),
                req.getPrice(),
                owner        // ✅ thêm owner
        );

        return ResponseEntity.ok(
                new ApiResponse("Override price set successfully", null)
        );
    }





}



