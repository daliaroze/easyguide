package com.easyguide.backend.service;

import com.easyguide.backend.dto.AuthUserResponse;
import com.easyguide.backend.dto.RegisterRequest;
import com.easyguide.backend.exception.EmailAlreadyRegisteredException;
import com.easyguide.backend.exception.InvalidCredentialsException;
import com.easyguide.backend.model.User;
import com.easyguide.backend.repository.UserRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthService.
 *
 * The repository is a Mockito mock (no database).
 * The PasswordEncoder is a real BCrypt encoder with a low cost factor (4)
 * so that hashing is real but fast. It is wrapped in a spy so we can
 * verify how it was called.
 */
class AuthServiceTest {

    private static final String VALID_PASSWORD = "correct horse battery";

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = spy(new BCryptPasswordEncoder(4));
        authService = new AuthService(userRepository, passwordEncoder);

        // The constructor hashes a dummy password once. Clear that call
        // so each test only sees its own interactions.
        clearInvocations(passwordEncoder);
    }

    // ---------------------------------------------------------------
    // Registration
    // ---------------------------------------------------------------

    @Test
    void register_withValidInput_savesNormalizedEmailAndBcryptHash() {
        when(userRepository.findByEmail("maya@example.com"))
                .thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuthUserResponse response = authService.register(
                new RegisterRequest("Maya", "  Maya@Example.COM ", VALID_PASSWORD)
        );

        assertEquals("maya@example.com", response.email());
        assertEquals("Maya", response.name());

        verify(userRepository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(user ->
                user.getEmail().equals("maya@example.com")
                        && !user.getPasswordHash().equals(VALID_PASSWORD)
                        && user.getPasswordHash().startsWith("$2")
                        && passwordEncoder.matches(VALID_PASSWORD, user.getPasswordHash())
        ));
    }

    @Test
    void register_withElevenCharacters_isRejected() {
        String elevenChars = "abcdefghijk";

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(new RegisterRequest("Maya", "maya@example.com", elevenChars))
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void register_withExactlyTwelveCharacters_isAccepted() {
        stubSuccessfulSave();

        authService.register(new RegisterRequest("Maya", "maya@example.com", "abcdefghijkl"));

        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void register_countsCodePointsNotJavaChars() {
        // Each emoji is 1 code point but 2 Java chars (a surrogate pair).
        // 6 emoji = 12 Java chars, but only 6 characters for a human.
        String sixEmoji = "😀😀😀😀😀😀";
        assertEquals(12, sixEmoji.length());

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(new RegisterRequest("Maya", "maya@example.com", sixEmoji))
        );
    }

    @Test
    void register_withHebrewPasswordOf72Bytes_isAccepted() {
        // Each Hebrew letter is 2 bytes in UTF-8: 36 letters = 72 bytes.
        String hebrew36 = "א".repeat(36);
        assertEquals(72, hebrew36.getBytes(StandardCharsets.UTF_8).length);
        stubSuccessfulSave();

        authService.register(new RegisterRequest("Maya", "maya@example.com", hebrew36));

        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void register_withHebrewPasswordOf74Bytes_isRejectedWithoutHashing() {
        // 37 Hebrew letters = 74 bytes: above BCrypt's 72-byte limit.
        String hebrew37 = "א".repeat(37);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(new RegisterRequest("Maya", "maya@example.com", hebrew37))
        );

        verify(passwordEncoder, never()).encode(anyString());
        verifyNoInteractions(userRepository);
    }

    @Test
    void register_withAsciiPasswordOf73Bytes_isRejected() {
        String ascii73 = "a".repeat(73);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(new RegisterRequest("Maya", "maya@example.com", ascii73))
        );
    }

    @Test
    void register_keepsSpacesInPassword() {
        // Passwords are never trimmed: "  password  " and "password" differ.
        String withSpaces = "  my secret phrase  ";
        stubSuccessfulSave();

        authService.register(new RegisterRequest("Maya", "maya@example.com", withSpaces));

        verify(userRepository).saveAndFlush(org.mockito.ArgumentMatchers.argThat(user ->
                passwordEncoder.matches(withSpaces, user.getPasswordHash())
                        && !passwordEncoder.matches(withSpaces.trim(), user.getPasswordHash())
        ));
    }

    @Test
    void register_withExistingEmail_throwsAndDoesNotSave() {
        when(userRepository.findByEmail("maya@example.com"))
                .thenReturn(Optional.of(new User("Maya", "maya@example.com", "hash")));

        assertThrows(
                EmailAlreadyRegisteredException.class,
                () -> authService.register(new RegisterRequest("Other", "MAYA@example.com", VALID_PASSWORD))
        );

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void register_whenDatabaseUniqueConstraintFails_throwsEmailAlreadyRegistered() {
        // Simulates a race: two requests pass findByEmail at the same time,
        // and the database unique constraint rejects the second insert.
        when(userRepository.findByEmail("maya@example.com"))
                .thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(User.class)))
                .thenThrow(integrityViolation("users_email_key"));

        assertThrows(
                EmailAlreadyRegisteredException.class,
                () -> authService.register(new RegisterRequest("Maya", "maya@example.com", VALID_PASSWORD))
        );
    }

    @Test
    void register_whenOtherConstraintFails_rethrowsOriginalException() {
        when(userRepository.findByEmail("maya@example.com"))
                .thenReturn(Optional.empty());
        DataIntegrityViolationException other = integrityViolation("some_other_constraint");
        when(userRepository.saveAndFlush(any(User.class))).thenThrow(other);

        DataIntegrityViolationException thrown = assertThrows(
                DataIntegrityViolationException.class,
                () -> authService.register(new RegisterRequest("Maya", "maya@example.com", VALID_PASSWORD))
        );

        assertSame(other, thrown);
    }

    // ---------------------------------------------------------------
    // Authentication (login)
    // ---------------------------------------------------------------

    @Test
    void authenticate_withCorrectPassword_returnsUser() {
        User maya = userWithPassword("maya@example.com", VALID_PASSWORD);
        when(userRepository.findByEmail("maya@example.com")).thenReturn(Optional.of(maya));

        User result = authService.authenticate(" MAYA@example.com ", VALID_PASSWORD);

        assertSame(maya, result);
    }

    @Test
    void authenticate_withWrongPassword_throwsInvalidCredentials() {
        User maya = userWithPassword("maya@example.com", VALID_PASSWORD);
        when(userRepository.findByEmail("maya@example.com")).thenReturn(Optional.of(maya));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("maya@example.com", "wrong password here")
        );
    }

    @Test
    void authenticate_withUnknownEmail_stillRunsBcrypt() {
        // Timing-attack mitigation: an unknown email must still cost one
        // BCrypt comparison, so response time does not reveal which
        // emails are registered.
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("ghost@example.com", VALID_PASSWORD)
        );

        verify(passwordEncoder).matches(eq(VALID_PASSWORD), anyString());
    }

    @Test
    void authenticate_unknownEmailAndWrongPassword_throwSameMessage() {
        User maya = userWithPassword("maya@example.com", VALID_PASSWORD);
        when(userRepository.findByEmail("maya@example.com")).thenReturn(Optional.of(maya));
        when(userRepository.findByEmail("ghost@example.com")).thenReturn(Optional.empty());

        String wrongPasswordMessage = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("maya@example.com", "wrong password here")
        ).getMessage();
        String unknownEmailMessage = assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("ghost@example.com", "wrong password here")
        ).getMessage();

        assertEquals(wrongPasswordMessage, unknownEmailMessage);
    }

    @Test
    void authenticate_developmentPlaceholderUser_cannotLogIn() {
        User devUser = new User("Dev", "dev@easyguide.local", "DEV_ONLY_NO_LOGIN");
        when(userRepository.findByEmail("dev@easyguide.local")).thenReturn(Optional.of(devUser));

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("dev@easyguide.local", "DEV_ONLY_NO_LOGIN")
        );
    }

    @Test
    void authenticate_withPasswordOver72Bytes_isRejectedBeforeLookup() {
        // BCrypt ignores bytes after 72. Without this check, a password
        // that shares the first 72 bytes with the real one would match.
        String oversized = "a".repeat(73);

        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("maya@example.com", oversized)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void authenticate_withNullPassword_throwsInvalidCredentials() {
        assertThrows(
                InvalidCredentialsException.class,
                () -> authService.authenticate("maya@example.com", null)
        );
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private void stubSuccessfulSave() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private User userWithPassword(String email, String rawPassword) {
        String hash = new BCryptPasswordEncoder(4).encode(rawPassword);
        assertNotEquals(rawPassword, hash);
        assertTrue(hash.startsWith("$2"));
        return new User("Maya", email, hash);
    }

    private DataIntegrityViolationException integrityViolation(String constraintName) {
        ConstraintViolationException cause = new ConstraintViolationException(
                "duplicate key value violates unique constraint",
                new SQLException("duplicate key", "23505"),
                constraintName
        );
        return new DataIntegrityViolationException("could not execute statement", cause);
    }
}
