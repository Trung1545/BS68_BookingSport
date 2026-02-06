package com.example.demo.repository;

import com.example.demo.dto.response.FieldMarkerResponse;
import com.example.demo.model.Field;
import com.example.demo.enums.FieldStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FieldRepository extends JpaRepository<Field, Long> {

    List<Field> findByStatus(FieldStatus status);

    List<Field> findByOwner_Id(Long ownerId);

    @Query("""
        select new com.example.demo.dto.response.FieldMarkerResponse(
            f.id, f.name, f.address, f.latitude, f.longitude
        )
        from Field f
        where f.status = :status
          and f.latitude is not null
          and f.longitude is not null
          and f.latitude between :minLat and :maxLat
          and f.longitude between :minLng and :maxLng
    """)
    List<FieldMarkerResponse> findMarkersInBox(
            @Param("status") FieldStatus status,
            @Param("minLat") double minLat,
            @Param("maxLat") double maxLat,
            @Param("minLng") double minLng,
            @Param("maxLng") double maxLng
    );
}

