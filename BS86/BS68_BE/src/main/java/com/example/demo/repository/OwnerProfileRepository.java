package com.example.demo.repository;

import com.example.demo.model.OwnerProfile;
import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OwnerProfileRepository
        extends JpaRepository<OwnerProfile, Long> {

    Optional<OwnerProfile> findByUser(User user);
}

