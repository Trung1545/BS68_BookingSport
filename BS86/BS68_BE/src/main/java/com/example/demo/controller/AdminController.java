package com.example.demo.controller;

import com.example.demo.dto.response.ApiResponse;
import com.example.demo.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @PostMapping("/owners/verifications/{id}/approve")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<ApiResponse> approveOwner(@PathVariable Long id) {
        adminService.approveOwner(id);
        return ResponseEntity.ok(
                new ApiResponse("Owner approved successfully", null)
        );
    }


    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/fields/{fieldId}/approve")
    public ResponseEntity<ApiResponse> approveField(@PathVariable Long fieldId) {
        adminService.approveField(fieldId);
        return ResponseEntity.ok(
                new ApiResponse("Field approved successfully", null)
        );
    }
}


