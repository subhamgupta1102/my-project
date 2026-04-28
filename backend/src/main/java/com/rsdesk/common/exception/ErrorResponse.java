package com.rsdesk.common.exception;

import java.time.LocalDateTime;
import java.util.Map;

public class ErrorResponse {

    private boolean success = false;
    private LocalDateTime timestamp;
    private ErrorDetail error;
    private String path;

    public ErrorResponse(ErrorCode code, String message,
                         Map<String, Object> details, String path) {
        this.timestamp = LocalDateTime.now();
        this.error = new ErrorDetail(code.name(), message, details);
        this.path = path;
    }

    public boolean isSuccess() { return success; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public ErrorDetail getError() { return error; }
    public String getPath() { return path; }

    // 🔒 inner class
    public static class ErrorDetail {
        private String code;
        private String message;
        private Map<String, Object> details;

        public ErrorDetail(String code, String message, Map<String, Object> details) {
            this.code = code;
            this.message = message;
            this.details = details;
        }

        public String getCode() { return code; }
        public String getMessage() { return message; }
        public Map<String, Object> getDetails() { return details; }
    }
}
