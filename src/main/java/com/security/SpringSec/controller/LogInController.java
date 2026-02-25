package com.security.SpringSec.controller;

import com.security.SpringSec.dto.CustomerDTO;
import com.security.SpringSec.filter.JWTTokenGenerator;
import com.security.SpringSec.model.Customers;
import com.security.SpringSec.repo.CustomerRepo;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class LogInController {
    private final CustomerRepo customerRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JWTTokenGenerator jwtTokenGenerator;


    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody CustomerDTO customerDTO) {
        if (customerRepo.existsByUsername(customerDTO.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        String hashedPassword = passwordEncoder.encode(customerDTO.getPassword());
        customerDTO.setPassword(hashedPassword);
        Customers customer = new Customers();
        customer.setUsername(customerDTO.getUsername());
        customer.setPassword(customerDTO.getPassword());
        Customers savedCustomer = customerRepo.save(customer);

        return new ResponseEntity<>(jwtTokenGenerator.generateToken(customerDTO.getUsername()), HttpStatus.CREATED);

    }



    public String verify(CustomerDTO customerDTO) {
        Authentication authentication =
                authManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                customerDTO.getUsername(),
                                customerDTO.getPassword()
                        )
                );
        if (authentication.isAuthenticated()) {
            return "User is authenticated";
        } else {
            return "Authentication failed";
        }
    }
}
