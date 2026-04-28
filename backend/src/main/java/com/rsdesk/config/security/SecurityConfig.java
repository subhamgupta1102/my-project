package com.rsdesk.config.security;

import com.rsdesk.auth.filter.JwtAuthFilter;
import com.rsdesk.auth.security.SecurityExceptionHandler; // ✅ IMPORTANT IMPORT
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final SecurityExceptionHandler securityExceptionHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
                .cors(cors -> {})   // 🔥 THIS LINE ADD KARO
                .csrf(AbstractHttpConfigurer::disable)

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(securityExceptionHandler)
                        .accessDeniedHandler(securityExceptionHandler)
                )

                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/ws",
                                "/ws/**",
                                "/ws/info/**"
                        ).permitAll()

                        .requestMatchers(
                                "/**/*.html",
                                "/**/*.js",
                                "/**/*.css",
                                "/**/*.map",
                                "/favicon.ico"
                        ).permitAll()

                        .requestMatchers("/api/auth/**").permitAll()

                        // 🔐 ONLY ADMIN CAN MANAGE USERS
                        .requestMatchers("/api/users/me")
                        .hasAnyRole("ADMIN", "AGENT")

                        .requestMatchers("/api/users/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/tickets/**")
                        .hasAnyRole("ADMIN", "AGENT")

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
