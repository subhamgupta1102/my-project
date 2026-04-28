package com.rsdesk.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rsdesk.common.dto.ApiErrorResponse;
import com.rsdesk.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@RequiredArgsConstructor
@Component
public class SecurityExceptionHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final ObjectMapper objectMapper; // ✅ DO NOT instantiate

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {

        ApiErrorResponse error = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                ErrorCode.AUTHENTICATION_FAILED.name(),
                "Authentication required",
                null,
                request.getRequestURI()
        );

        writeResponse(response, error, HttpStatus.UNAUTHORIZED);
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException accessDeniedException
    ) throws IOException {

        ApiErrorResponse error = new ApiErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                ErrorCode.ACCESS_DENIED.name(),
                "Access denied",
                null,
                request.getRequestURI()
        );

        writeResponse(response, error, HttpStatus.FORBIDDEN);
    }

    private void writeResponse(
            HttpServletResponse response,
            ApiErrorResponse error,
            HttpStatus status
    ) throws IOException {

        response.setStatus(status.value());
        response.setContentType("application/json");
        response.getWriter().write(
                objectMapper.writeValueAsString(error)
        );
    }
}
