package com.example.demo.repository;

import com.example.demo.model.FieldVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FieldVerificationRepository
        extends JpaRepository<FieldVerification, Long> {

    Optional<FieldVerification> findByFieldId(Long fieldId);
}
