package com.easyguide.backend.dto;

import com.easyguide.backend.model.User;

public record AuthUserResponse(Long id, String name, String email) {

    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}