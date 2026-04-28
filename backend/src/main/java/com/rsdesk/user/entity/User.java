package com.rsdesk.user.entity;

import com.rsdesk.user.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "rsd_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;
    private LocalDateTime lastLoginAt;
    private LocalDateTime currentLoginAt;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    private boolean active;

    @Column(unique = true)
    private String mobileNumber;   // 🔥 NEW FIELD

    @Column(unique = true)
    private String aadhaarNumber;  // 🔥 NEW FIELD

    private LocalDateTime createdAt = LocalDateTime.now();
}