package com.ecomm.shopEase.exceptions.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiError {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    private String path;           // API endpoint
    private int status;            // HTTP Status code
    private String error;          // Status reason phrase
    private String exception;      // Exception class name
    private String message;        // Custom error message
}

//{
//        "timestamp": "2025-09-13 17:45:12",
//        "path": "/api/products/99",
//        "status": 404,
//        "error": "Not Found",
//        "exception": "ResourceNotFoundException",
//        "message": "Product not found with ID: 99"
//}
