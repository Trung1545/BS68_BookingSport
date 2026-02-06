package com.example.demo.dto.response;

public record FieldMarkerResponse(
    Long id,
    String name,
    String address,
    Double latitude,
    Double longitude
) {}
