package com.easyguide.backend.exception;

public class GuideNotFoundException extends RuntimeException {

    public GuideNotFoundException(String message) {
        super(message);
    }
}