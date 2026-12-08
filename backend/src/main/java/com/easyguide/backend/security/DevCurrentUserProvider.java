package com.easyguide.backend.security;

import com.easyguide.backend.model.User;
import com.easyguide.backend.repository.UserRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DevCurrentUserProvider {

    private static final String DEV_EMAIL = "dev@easyguide.local";
    private final UserRepository userRepository;

    public DevCurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Long getCurrentUserId() {
        User devUser = userRepository.findByEmail(DEV_EMAIL)
                .orElseThrow(() ->
                        new IllegalStateException("Development user not found"));

        return devUser.getId();
    }
}