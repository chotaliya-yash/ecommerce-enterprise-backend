package com.example.ecommerce.Error;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiError {

    private LocalDateTime timeStrap;
    private String error;
    private HttpStatus httpStatus;

    public ApiError(String error, HttpStatus httpStatus) {
        this.timeStrap = LocalDateTime.now();
        this.error = error;
        this.httpStatus = httpStatus;
    }
}
