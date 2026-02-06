package com.example.demo.model;

import com.example.demo.enums.CourtStatus;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "courts",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"field_id", "court_number"})
        })
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "field_id", nullable = false)
    private Field field;

    private Integer courtNumber; // 1,2,3,4,5...

    @Enumerated(EnumType.STRING)
    private CourtStatus status; // ACTIVE, MAINTENANCE
}
