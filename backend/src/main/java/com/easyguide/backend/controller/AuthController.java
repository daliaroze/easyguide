package com.easyguide.backend.controller;

import com.easyguide.backend.dto.AuthUserResponse;
import com.easyguide.backend.dto.LoginRequest;
import com.easyguide.backend.dto.RegisterRequest;
import com.easyguide.backend.model.User;
import com.easyguide.backend.security.CurrentUserProvider;
import com.easyguide.backend.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserProvider currentUserProvider;
    private final SecurityContextRepository contextRepository;
    private final HttpSessionCsrfTokenRepository csrfRepository;

    public AuthController(
            AuthService authService,
            CurrentUserProvider currentUserProvider,
            SecurityContextRepository contextRepository,
            HttpSessionCsrfTokenRepository csrfRepository
    ) {
        this.authService = authService;
        this.currentUserProvider = currentUserProvider;
        this.contextRepository = contextRepository;
        this.csrfRepository = csrfRepository;
    }

    @GetMapping("/csrf")
    public ResponseEntity<Map<String, String>> csrf(CsrfToken csrfToken) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("token", csrfToken.getToken()));
    }

    @PostMapping("/register")
    public ResponseEntity<AuthUserResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    @PostMapping("/login")
    public AuthUserResponse login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse
    ) {
        User user = authService.authenticate(request.email(), request.password());

        if (servletRequest.getSession(false) != null) {
            servletRequest.changeSessionId();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        user.getId().toString(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_MANAGER"))
                )
        );

        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(
                context, servletRequest, servletResponse);

        csrfRepository.saveToken(
                null, servletRequest, servletResponse);

        return AuthUserResponse.from(user);
    }

    @GetMapping("/me")
    public AuthUserResponse me() {
        return AuthUserResponse.from(
                authService.findById(currentUserProvider.getCurrentUserId()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        csrfRepository.saveToken(null, request, response);

        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }

        SecurityContextHolder.clearContext();
    }
}