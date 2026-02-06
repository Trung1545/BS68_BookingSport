package com.example.demo.service;

import com.example.demo.enums.FieldStatus;
import com.example.demo.enums.UserStatus;
import com.example.demo.enums.VerificationStatus;
import com.example.demo.model.FieldVerification;
import com.example.demo.model.OwnerVerification;
import com.example.demo.model.User;
import com.example.demo.repository.FieldVerificationRepository;
import com.example.demo.repository.OwnerVerificationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final OwnerVerificationRepository ownerVerRepo;
    private final FieldVerificationRepository fieldVerRepo;

    @Transactional
    public void approveOwner(Long verificationId) {

        OwnerVerification ov = ownerVerRepo.findById(verificationId)
                .orElseThrow(() -> new RuntimeException("Owner verification not found"));

        if (ov.getStatus() == VerificationStatus.APPROVED) {
            throw new RuntimeException("Owner already approved");
        }

        ov.setStatus(VerificationStatus.APPROVED);

        User user = ov.getOwner().getUser();
        user.setStatus(UserStatus.ACTIVE);
    }

    @Transactional
    public void approveField(Long fieldId) {

        FieldVerification fv = fieldVerRepo
                .findByFieldId(fieldId)
                .orElseThrow(() -> new RuntimeException("Field verification not found"));

        if (fv.getStatus() == VerificationStatus.APPROVED) {
            throw new RuntimeException("Field already approved");
        }

        fv.setStatus(VerificationStatus.APPROVED);
        fv.getField().setStatus(FieldStatus.ACTIVE);
    }
}

