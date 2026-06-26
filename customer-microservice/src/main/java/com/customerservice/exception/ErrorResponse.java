package com.customerservice.exception;

import lombok.*;

@Data
@AllArgsConstructor
@Builder
public class ErrorResponse {
    private int status;
    private String message;
    private String error;
    private long timestamp;
    private String path;
    private String details;
}
