
package com.easyguide.backend.security;

import tools.jackson.databind.ObjectMapper;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import java.util.Map;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    HttpSessionCsrfTokenRepository csrfTokenRepository() {
        HttpSessionCsrfTokenRepository repository =
                new HttpSessionCsrfTokenRepository();

        repository.setHeaderName("X-CSRF-TOKEN");

        return repository;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            HttpSessionCsrfTokenRepository csrfRepository,
            SecurityContextRepository contextRepository,
            ObjectMapper objectMapper
    ) throws Exception {

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepository))

                .securityContext(context -> context
                        .securityContextRepository(contextRepository))

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/csrf"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        .requestMatchers(
                                "/api/auth/me",
                                "/api/auth/logout",
                                "/api/guides/**"
                        ).authenticated()

                        .anyRequest().denyAll())

                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .logout(logout -> logout.disable())
                .requestCache(cache -> cache.disable())

                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(
                                (request, response, ex) ->
                                        writeError(
                                                response,
                                                objectMapper,
                                                401,
                                                "UNAUTHORIZED",
                                                "Authentication required"
                                        ))
                        .accessDeniedHandler(
                                (request, response, ex) ->
                                        writeError(
                                                response,
                                                objectMapper,
                                                403,
                                                "FORBIDDEN",
                                                "Access denied"
                                        )));

        return http.build();
    }

    private static void writeError(
            HttpServletResponse response,
            ObjectMapper mapper,
            int status,
            String code,
            String message
    ) throws java.io.IOException {

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");

        mapper.writeValue(
                response.getOutputStream(),
                Map.of(
                        "code", code,
                        "message", message
                )
        );
    }
}
