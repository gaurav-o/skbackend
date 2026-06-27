package com.splitkaro.service;

import com.splitkaro.DTO.Request.LoginRequest;
import com.splitkaro.DTO.Request.RegisterRequest;
import com.splitkaro.DTO.Response.AuthResponse;
import com.splitkaro.entity.User;
import com.splitkaro.repository.UserRepository;
import com.splitkaro.Security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone already registered");
        }

        User user = User.builder()
                .phone(request.getPhone())
                .name(request.getName())
                .password(passwordEncoder.encode(request.getPassword()))
                .isActive(true)
                .lastLoginAt(LocalDateTime.now())
                .build();

        userRepository.save(user);
        String token = jwtUtil.generateToken(user.getPhone());
        return new AuthResponse(token, user.getName(), user.getPhone());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        user.setActive(true);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getPhone());
        return new AuthResponse(token, user.getName(), user.getPhone());
    }

    public void logout(String token) {
        jwtUtil.blacklistToken(token);
    }
}