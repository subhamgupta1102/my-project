package com.rsdesk.user.repository;

import com.rsdesk.user.entity.User;
import com.rsdesk.user.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByMobileNumber(String mobileNumber);
    boolean existsByAadhaarNumber(String aadhaarNumber);
    List<User> findByRole(UserRole role);
}
