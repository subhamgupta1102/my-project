package com.rsdesk.common.dto;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ApiErrorResponse {

    private LocalDateTime timestamp;
    private int status;

    // 🔑 machine-readable (for UI logic)
    private String errorCode;

    // 🧾 human-readable
    private String message;

    // 🧠 extra info (validation errors, etc.)
    private Object details;

    // 🌐 request path
    private String path;

    public ApiErrorResponse(
            LocalDateTime timestamp,
            int status,
            String errorCode,
            String message,
            Object details,
            String path
    ) {
        this.timestamp = timestamp;
        this.status = status;
        this.errorCode = errorCode;
        this.message = message;
        this.details = details;
        this.path = path;
    }
}
