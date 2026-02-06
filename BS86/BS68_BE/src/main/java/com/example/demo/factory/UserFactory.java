package com.example.demo.factory;

import com.example.demo.dto.request.CustomerRegisterRequest;
import com.example.demo.model.CustomerProfile;
import com.example.demo.model.OwnerProfile;
import com.example.demo.model.User;
import com.example.demo.repository.CustomerProfileRepository;
import com.example.demo.repository.OwnerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserFactory {

    private final CustomerProfileRepository customerRepo;
    private final OwnerProfileRepository ownerRepo;

    public CustomerProfile createCustomer(User user, CustomerRegisterRequest req) {

        CustomerProfile c = new CustomerProfile();
        c.setUser(user);
        c.setSportPreference(req.getSportPreference());
        c.setLevel(req.getLevel());
        c.setLocation(req.getLocation());

        return customerRepo.save(c);
    }

    public OwnerProfile createOwner(User user) {

        OwnerProfile o = new OwnerProfile();
        o.setUser(user);
        return ownerRepo.save(o);
    }
}


