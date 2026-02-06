package com.example.demo.model;

import com.example.demo.enums.FieldStatus;
import com.example.demo.enums.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Getter @Setter
@Table(name = "field")
public class    Field {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore
    private OwnerProfile owner;

    private String name;
    private String address;
    private String sportType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldStatus status;

    @OneToOne(mappedBy = "field", cascade = CascadeType.ALL)
    @JsonIgnore
    private FieldVerification verification;

    private Double latitude;
    private Double longitude;

}


