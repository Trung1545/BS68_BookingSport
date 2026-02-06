package com.example.demo.repository;

import com.example.demo.model.OwnerVerification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OwnerVerificationRepository
        extends JpaRepository<OwnerVerification, Long> {
}

