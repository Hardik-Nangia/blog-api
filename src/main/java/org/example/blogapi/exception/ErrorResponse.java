package org.example.blogapi.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        int status,
        String error,
        String message,
        LocalDateTime timestamp,
        Map<String,String> errors
) {
    public ErrorResponse(int status,String error,String message,LocalDateTime timestamp) {
        this(status,error,message,timestamp,null);
    }
}
