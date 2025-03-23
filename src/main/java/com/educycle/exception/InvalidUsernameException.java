package com.educycle.exception;

// 遵循大驼峰命名规范
public class InvalidUsernameException extends RuntimeException {
    public InvalidUsernameException(String message) {
        super(message);
    }
}