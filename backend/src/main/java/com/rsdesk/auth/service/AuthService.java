package com.rsdesk.auth.service;

import com.rsdesk.auth.jwt.JwtUtil;
import com.rsdesk.user.entity.User;
import com.rsdesk.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;


@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String login(String email, String password) {

        System.out.println("STEP 1");

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials")
                );

        System.out.println("STEP 2");

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        System.out.println("STEP 3");

        user.setLastLoginAt(user.getCurrentLoginAt());
        user.setCurrentLoginAt(java.time.LocalDateTime.now());

        userRepository.save(user);

        System.out.println("STEP 4");

        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        System.out.println("STEP 5");

        return token;
    }
}

