package com.educycle.exception;

import com.educycle.exception.BusinessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleAllExceptions(Exception ex) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("code", 500);
        response.put("message", "系统繁忙，请稍后再试");
        response.put("data", null);
        return ResponseEntity.status(500).body(response);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessException(BusinessException ex) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("code", ex.getCode());
        response.put("message", ex.getMessage());
        response.put("data", null);
        return ResponseEntity.status(400).body(response);
    }
}