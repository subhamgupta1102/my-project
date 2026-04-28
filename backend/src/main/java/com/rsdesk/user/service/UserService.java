    package com.rsdesk.user.service;

    import com.rsdesk.user.dto.CreateUserRequest;
    import com.rsdesk.user.entity.User;
    import com.rsdesk.user.repository.UserRepository;
    import lombok.RequiredArgsConstructor;
    import org.springframework.stereotype.Service;
    import org.springframework.security.crypto.password.PasswordEncoder;

    @Service
    @RequiredArgsConstructor
    public class UserService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;

        public User createUser(CreateUserRequest request) {

            if (userRepository.existsByEmail(request.getEmail())) {
                throw new RuntimeException("Email already exists");
            }

            if (request.getMobileNumber() != null &&
                    userRepository.existsByMobileNumber(request.getMobileNumber())) {
                throw new RuntimeException("Mobile already exists");
            }

            if (request.getAadhaarNumber() != null &&
                    userRepository.existsByAadhaarNumber(request.getAadhaarNumber())) {
                throw new RuntimeException("Aadhaar already exists");
            }

            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setRole(request.getRole());
            user.setActive(true);
            user.setPassword(passwordEncoder.encode(request.getPassword()));

            // 🔥 NEW FIELDS
            user.setMobileNumber(request.getMobileNumber());
            user.setAadhaarNumber(request.getAadhaarNumber());

            return userRepository.save(user);
        }
    }

