package com.example.AuthService.controller;

import com.example.AuthService.dto.AuthResponse;
import com.example.AuthService.dto.LoginRequest;
import com.example.AuthService.dto.RegisterRequest;
import com.example.AuthService.dto.ValidateResponse;
import com.example.AuthService.exception.BadRequestException;
import com.example.AuthService.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService service;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest req) {
        return service.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        return service.login(req);
    }

    @GetMapping("/validate")
    public ValidateResponse validate(@RequestHeader("Authorization") String header) {

        if(!header.contains("Bearer ")){
            throw new BadRequestException("Request Header Does not contains 'Bearer '");
        }

        String token = header.split("Bearer ")[1];
        return service.validate(token);
    }
}