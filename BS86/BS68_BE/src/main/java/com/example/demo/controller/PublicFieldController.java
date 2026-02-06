package com.example.demo.controller;

import com.example.demo.dto.response.FieldMarkerResponse;
import com.example.demo.enums.FieldStatus;
import com.example.demo.repository.FieldRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/public/fields")
public class PublicFieldController {

    private final FieldRepository fieldRepo;

    @GetMapping("/map")
    public List<FieldMarkerResponse> getMarkers(
            @RequestParam double minLat,
            @RequestParam double minLng,
            @RequestParam double maxLat,
            @RequestParam double maxLng
    ) {
        return fieldRepo.findMarkersInBox(FieldStatus.ACTIVE, minLat, maxLat, minLng, maxLng);

    }

}
