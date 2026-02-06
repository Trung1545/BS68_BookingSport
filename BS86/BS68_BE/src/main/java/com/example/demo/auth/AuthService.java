package com.example.demo.auth;

import com.example.demo.enums.FieldStatus;
import com.example.demo.enums.Role;
import com.example.demo.dto.response.AuthResponse;
import com.example.demo.dto.request.CustomerRegisterRequest;
import com.example.demo.dto.request.LoginRequest;
import com.example.demo.dto.request.OwnerRegisterRequest;
import com.example.demo.enums.UserStatus;
import com.example.demo.enums.VerificationStatus;
import com.example.demo.factory.UserFactory;
import com.example.demo.jwt.JwtUtil;
import com.example.demo.model.*;
import com.example.demo.repository.FieldRepository;
import com.example.demo.repository.FieldVerificationRepository;
import com.example.demo.repository.OwnerVerificationRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final UserFactory factory;
    private final JwtUtil jwtUtil;

    private final FieldRepository fieldRepo;
    private final OwnerVerificationRepository ownerVerRepo;
    private final FieldVerificationRepository fieldVerRepo;

    // ================= REGISTER CUSTOMER =================
    @Transactional
    public void registerCustomer(CustomerRegisterRequest req) {

        if (userRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setStatus(UserStatus.ACTIVE);

        // ✅ add role đúng cách
        user.addRole(Role.CUSTOMER);

        userRepo.save(user);
        factory.createCustomer(user, req);
    }

    // ================= REGISTER OWNER =================
    @Transactional
    public void registerOwner(OwnerRegisterRequest req) {

        if (userRepo.existsByEmail(req.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        // 1. User
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setStatus(UserStatus.PENDING);

        // ✅ add role OWNER
        user.addRole(Role.OWNER);

        userRepo.save(user);

        // 2. Owner profile
        OwnerProfile owner = factory.createOwner(user);

        // 3. Owner verification
        OwnerVerification ov = new OwnerVerification();
        ov.setOwner(owner);
        ov.setIdCardNumber(req.getIdCardNumber());
        ov.setBusinessLicenseUrl(req.getBusinessLicenseUrl());
        ov.setStatus(VerificationStatus.PENDING);
        ownerVerRepo.save(ov);

        // 4. Field
        Field field = new Field();
        field.setOwner(owner);
        field.setName(req.getFieldName());
        field.setAddress(req.getAddress());
        field.setSportType(req.getSportType());
        field.setLatitude(req.getLatitude());
        field.setLongitude(req.getLongitude());
        field.setStatus(FieldStatus.PENDING_VERIFICATION);
        fieldRepo.save(field);

        // validate lat/lng nếu muốn bắt buộc pin
        if (req.getLatitude() != null && (req.getLatitude() < -90 || req.getLatitude() > 90)) {
            throw new RuntimeException("Invalid latitude");
        }
        if (req.getLongitude() != null && (req.getLongitude() < -180 || req.getLongitude() > 180)) {
            throw new RuntimeException("Invalid longitude");
        }

        // 5. Field verification
        FieldVerification fv = new FieldVerification();
        fv.setField(field);
        fv.setLandCertificateUrl(req.getLandCertificateUrl());
        fv.setFieldImagesUrl(req.getFieldImagesUrl());
        fv.setStatus(VerificationStatus.PENDING);
        fieldVerRepo.save(fv);

        field.setVerification(fv);
    }

    // ================= LOGIN =================
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {

        User user = userRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new RuntimeException("Account is not active");
        }

        // ✅ LẤY ROLE
        List<String> roles = user.getRoles()
                .stream()
                .map(ur -> ur.getRole().name())
                .toList();

        String token = jwtUtil.generateToken(
                user.getEmail(),
                roles
        );

        return new AuthResponse(
                token,
                roles,
                user.getEmail()
        );
    }
}

