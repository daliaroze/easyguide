package com.easyguide.backend.security;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static com.easyguide.backend.security.AuthTestHelper.CSRF_HEADER;
import static com.easyguide.backend.security.AuthTestHelper.PASSWORD;
import static com.easyguide.backend.security.AuthTestHelper.loginJson;
import static com.easyguide.backend.security.AuthTestHelper.registerJson;
import static com.easyguide.backend.security.AuthTestHelper.uniqueEmail;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Real HTTP tests: the application starts on a random port and we talk
 * to it with java.net.http.HttpClient, like a browser would.
 *
 * MockMvc does not produce real Set-Cookie headers, so the cookie
 * attributes (HttpOnly, SameSite, Secure) can only be verified here.
 *
 * We manage the JSESSIONID cookie by hand on purpose: it makes the
 * session lifecycle visible in the test.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class SessionCookieHttpIntegrationTest {

    @LocalServerPort
    private int port;

    @Value("${server.servlet.session.timeout}")
    private Duration sessionTimeout;

    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void sessionTimeout_isSixtyMinutes() {
        // We cannot wait 60 minutes in a test, so we verify the configuration.
        assertEquals(Duration.ofMinutes(60), sessionTimeout);
    }

    @Test
    void login_rotatesSessionCookie_withHardenedAttributes() throws Exception {
        String email = uniqueEmail("Maya");

        // 1. Anonymous visit: the server creates a session for the CSRF token.
        HttpResponse<String> csrf = send(get("/api/auth/csrf", null));
        String anonymousCookie = sessionCookie(csrf).orElseThrow();
        String anonymousId = cookieValue(anonymousCookie);
        String token = JsonPath.read(csrf.body(), "$.token");

        send(postJson("/api/auth/register", anonymousId, token,
                registerJson("Maya", email, PASSWORD)));

        // 2. Login with the anonymous session.
        HttpResponse<String> login = send(postJson("/api/auth/login", anonymousId, token,
                loginJson(email, PASSWORD)));
        assertEquals(200, login.statusCode());

        String authenticatedCookie = sessionCookie(login).orElseThrow();
        String authenticatedId = cookieValue(authenticatedCookie);

        // Session fixation protection: a new session ID after login.
        assertNotEquals(anonymousId, authenticatedId);

        // Cookie hardening from application.properties.
        String attributes = authenticatedCookie.toLowerCase();
        assertTrue(attributes.contains("httponly"), "HttpOnly missing: " + authenticatedCookie);
        assertTrue(attributes.contains("samesite=lax"), "SameSite=Lax missing: " + authenticatedCookie);
        assertTrue(attributes.contains("secure"), "Secure missing: " + authenticatedCookie);

        // 3. The new ID is authenticated, the old one is not.
        assertEquals(200, send(get("/api/auth/me", authenticatedId)).statusCode());
        assertEquals(401, send(get("/api/auth/me", anonymousId)).statusCode());
    }

    @Test
    void logout_makesTheOldSessionCookieUseless() throws Exception {
        String email = uniqueEmail("Maya");

        HttpResponse<String> csrf = send(get("/api/auth/csrf", null));
        String sessionId = cookieValue(sessionCookie(csrf).orElseThrow());
        String token = JsonPath.read(csrf.body(), "$.token");

        send(postJson("/api/auth/register", sessionId, token, registerJson("Maya", email, PASSWORD)));
        HttpResponse<String> login = send(postJson("/api/auth/login", sessionId, token,
                loginJson(email, PASSWORD)));
        sessionId = cookieValue(sessionCookie(login).orElseThrow());

        HttpResponse<String> freshCsrf = send(get("/api/auth/csrf", sessionId));
        String freshToken = JsonPath.read(freshCsrf.body(), "$.token");

        HttpResponse<String> logout = send(postJson("/api/auth/logout", sessionId, freshToken, ""));
        assertEquals(204, logout.statusCode());

        // Someone who copied the cookie before logout cannot use it.
        assertEquals(401, send(get("/api/auth/me", sessionId)).statusCode());
        assertEquals(401, send(get("/api/guides", sessionId)).statusCode());
    }

    // ---------------------------------------------------------------
    // Minimal HTTP helpers
    // ---------------------------------------------------------------

    private HttpRequest get(String path, String sessionId) {
        HttpRequest.Builder builder = HttpRequest.newBuilder(uri(path)).GET();
        if (sessionId != null) {
            builder.header("Cookie", "JSESSIONID=" + sessionId);
        }
        return builder.build();
    }

    private HttpRequest postJson(String path, String sessionId, String csrfToken, String json) {
        return HttpRequest.newBuilder(uri(path))
                .header("Cookie", "JSESSIONID=" + sessionId)
                .header(CSRF_HEADER, csrfToken)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private static Optional<String> sessionCookie(HttpResponse<?> response) {
        List<String> cookies = response.headers().allValues("Set-Cookie");
        return cookies.stream().filter(c -> c.startsWith("JSESSIONID=")).findFirst();
    }

    private static String cookieValue(String setCookieHeader) {
        return setCookieHeader.substring("JSESSIONID=".length(), setCookieHeader.indexOf(';'));
    }
}
