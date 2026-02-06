package com.example.demo.repository;

import com.example.demo.model.Court;
import com.example.demo.model.Field;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourtRepository extends JpaRepository<Court, Long> {

    boolean existsByFieldAndCourtNumber(Field field, Integer courtNumber);

    List<Court> findByFieldId(Long fieldId);
}

