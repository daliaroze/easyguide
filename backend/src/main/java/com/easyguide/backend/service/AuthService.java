
package com.easyguide.backend.service;

import com.easyguide.backend.dto.AuthUserResponse;
import com.easyguide.backend.dto.RegisterRequest;
import com.easyguide.backend.exception.EmailAlreadyRegisteredException;
import com.easyguide.backend.exception.InvalidCredentialsException;
import com.easyguide.backend.model.User;
import com.easyguide.backend.repository.UserRepository;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class AuthService {

    private static final int MIN_PASSWORD_LENGTH = 12;
    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.dummyPasswordHash = passwordEncoder.encode(
                java.util.UUID.randomUUID().toString()
        );
    }

    @Transactional
    public AuthUserResponse register(RegisterRequest request) {
        String name = request.name();
        String email = normalizeEmail(request.email());
        String password = request.password();

        validateRegistrationPassword(password);

        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyRegisteredException();
        }

        User user = new User(
                name,
                email,
                passwordEncoder.encode(password)
        );

        try {
            return AuthUserResponse.from(
                    userRepository.saveAndFlush(user)
            );
        } catch (DataIntegrityViolationException exception) {
            if (isDuplicateEmail(exception)) {
                throw new EmailAlreadyRegisteredException();
            }

            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public User authenticate(String email, String password) {
        if (password == null
                || passwordBytes(password) > MAX_PASSWORD_BYTES) {
            throw new InvalidCredentialsException();
        }

        String normalizedEmail = normalizeEmail(email);

        User user = userRepository
                .findByEmail(normalizedEmail)
                .orElse(null);

        if (user == null
                || "DEV_ONLY_NO_LOGIN".equals(user.getPasswordHash())) {

            passwordEncoder.matches(password, dummyPasswordHash);

            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(
                password,
                user.getPasswordHash()
        )) {
            throw new InvalidCredentialsException();
        }

        return user;
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(InvalidCredentialsException::new);
    }

    private void validateRegistrationPassword(String password) {
        if (password == null
                || password.codePointCount(0, password.length())
                < MIN_PASSWORD_LENGTH
                || passwordBytes(password) > MAX_PASSWORD_BYTES) {

            throw new IllegalArgumentException(
                    "Password must contain at least 12 characters "
                            + "and at most 72 UTF-8 bytes"
            );
        }
    }

    private int passwordBytes(String password) {
        return password.getBytes(StandardCharsets.UTF_8).length;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isDuplicateEmail(Throwable exception) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof ConstraintViolationException violation
                    && "users_email_key".equals(
                    violation.getConstraintName()
            )) {
                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }
}
