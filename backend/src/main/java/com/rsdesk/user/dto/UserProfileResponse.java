package com.rsdesk.user.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserProfileResponse {

    private String name;
    private String role;
    private LocalDateTime lastLoginAt;
    private LocalDateTime currentLoginAt;
}