package com.taxi.user.controller;

import com.taxi.user.dto.AuthRequest;
import com.taxi.user.dto.AuthResponse;
import com.taxi.user.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        String token = jwtUtil.generateToken(request.getEmail(), request.getRole());
        return ResponseEntity.ok(new AuthResponse(token, request.getEmail(), request.getRole()));
    }
}
