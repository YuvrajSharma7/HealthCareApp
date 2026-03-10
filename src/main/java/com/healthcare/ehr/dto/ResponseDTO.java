package com.healthcare.ehr.dto;

import lombok.*;

/**
 * DTO for API responses
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseDTO<T> {

    private int statusCode;
    private String message;
    private T data;
    private String timestamp;
    private String errorDetails;

    public static <T> ResponseDTO<T> success(int statusCode, String message, T data) {
        return ResponseDTO.<T>builder()
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }

    public static <T> ResponseDTO<T> error(int statusCode, String message, String errorDetails) {
        return ResponseDTO.<T>builder()
                .statusCode(statusCode)
                .message(message)
                .errorDetails(errorDetails)
                .timestamp(java.time.LocalDateTime.now().toString())
                .build();
    }
}

