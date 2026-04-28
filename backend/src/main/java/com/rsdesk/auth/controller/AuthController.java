package com.rsdesk.auth.controller;

import com.rsdesk.auth.dto.LoginRequest;
import com.rsdesk.auth.service.AuthService;
import com.rsdesk.user.entity.User;
import com.rsdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.rsdesk.auth.jwt.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest request) {

        return authService.login(
                request.getEmail(),
                request.getPassword()
        );
    }
}

