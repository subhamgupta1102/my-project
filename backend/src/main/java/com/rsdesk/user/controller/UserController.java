package com.rsdesk.user.controller;

import com.rsdesk.user.dto.CreateUserRequest;
import com.rsdesk.user.dto.UserProfileResponse;
import com.rsdesk.user.entity.User;
import com.rsdesk.user.enums.UserRole;
import com.rsdesk.user.repository.UserRepository;
import com.rsdesk.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping
    public User createUser(@RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @GetMapping("/me")
    public UserProfileResponse getCurrentUser(org.springframework.security.core.Authentication authentication) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserProfileResponse response = new UserProfileResponse();
        response.setName(user.getName());
        response.setRole(user.getRole().name());
        response.setLastLoginAt(user.getLastLoginAt());
        response.setCurrentLoginAt(user.getCurrentLoginAt());

        return response;
    }

    @GetMapping("/agents")
    public List<String> getAllAgents() {
        return userRepository.findByRole(UserRole.AGENT)
                .stream()
                .map(User::getEmail)
                .toList();
    }
}

