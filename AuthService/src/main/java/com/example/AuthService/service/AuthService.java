package com.example.AuthService.service;

import com.example.AuthService.component.JwtUtil;
import com.example.AuthService.dao.RefreshTokenDao;
import com.example.AuthService.dao.UserDao;
import com.example.AuthService.dto.AuthResponse;
import com.example.AuthService.dto.LoginRequest;
import com.example.AuthService.dto.RegisterRequest;
import com.example.AuthService.dto.ValidateResponse;
import com.example.AuthService.entity.RefreshToken;
import com.example.AuthService.entity.Role;
import com.example.AuthService.entity.Status;
import com.example.AuthService.entity.User;
import com.example.AuthService.exception.InvalidAuthentication;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
public class AuthService {

    @Autowired
    private UserDao userDao;
    @Autowired
    private RefreshTokenDao refreshTokenDao;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtil jwtUtil;

    public String register(RegisterRequest req) {
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPasswordHash(encoder.encode(req.getPassword()));
        user.setRole(Role.CUSTOMER);
        user.setStatus(Status.ACTIVE);

        userDao.save(user);
        log.info("New User is Created as Customer");
        return "New User is Created as Customer";
    }

    public AuthResponse login(LoginRequest req) {
        User user = userDao.findByEmail(req.email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(req.password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }

        String accessToken =  jwtUtil.generateToken(user);
        String refreshToken = UUID.randomUUID().toString();

        RefreshToken rt = RefreshToken.builder()
                .userId(user.getUserId())
                .token(refreshToken)
                .expiredAt(LocalDateTime.now().plusDays(7))
                .build();
        refreshTokenDao.save(rt);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public ValidateResponse validate(String token) {

        Claims claims;
        try{
            claims = jwtUtil.extractAll(token);
        }
        catch (RuntimeException ex){
            throw new InvalidAuthentication("This is not correct token, Extraction is not working..");
        }

        if(jwtUtil.isExpired(token)){
            throw new InvalidAuthentication("Token is expired");
        }

        ValidateResponse res = new ValidateResponse();
        res.userId = claims.getSubject();
        res.role = claims.get("role", String.class);

        return res;
    }
}
