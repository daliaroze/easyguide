package com.easyguide.backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static com.easyguide.backend.security.AuthTestHelper.CSRF_HEADER;
import static com.easyguide.backend.security.AuthTestHelper.PASSWORD;
import static com.easyguide.backend.security.AuthTestHelper.loginJson;
import static com.easyguide.backend.security.AuthTestHelper.registerJson;
import static com.easyguide.backend.security.AuthTestHelper.uniqueEmail;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the authentication API.
 *
 * @SpringBootTest starts the whole application (real Security filter chain,
 * real services, real PostgreSQL test database). MockMvc sends requests
 * through the filter chain without opening a network port.
 *
 * Every test uses unique email addresses, so tests do not depend on each
 * other and no destructive cleanup is needed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private AuthTestHelper auth;
    private MockHttpSession session;

    @BeforeEach
    void setUp() {
        auth = new AuthTestHelper(mockMvc);
        session = new MockHttpSession();
    }

    // ---------------------------------------------------------------
    // CSRF endpoint
    // ---------------------------------------------------------------

    @Test
    void csrfEndpoint_isPublic_andMustNotBeCached() throws Exception {
        mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    @Test
    void csrfToken_isMaskedDifferentlyEachTime_butStaysReusable() throws Exception {
        // Spring Security masks (XORs) the same underlying token with fresh
        // random bytes on every response (BREACH protection), so the string
        // changes, yet every value stays valid while the session lives.
        String first = auth.csrfToken(session);
        String second = auth.csrfToken(session);
        assertNotEquals(first, second);

        registerWithToken(first).andExpect(status().isCreated());
        registerWithToken(first).andExpect(status().isCreated());  // reused
        registerWithToken(second).andExpect(status().isCreated());
    }

    private org.springframework.test.web.servlet.ResultActions registerWithToken(String token)
            throws Exception {

        return mockMvc.perform(post("/api/auth/register")
                .session(session)
                .header(CSRF_HEADER, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerJson("Maya", uniqueEmail("Maya"), PASSWORD)));
    }

    // ---------------------------------------------------------------
    // Registration
    // ---------------------------------------------------------------

    @Test
    void register_withValidCsrf_returns201_withoutPasswordFields() throws Exception {
        String email = uniqueEmail("Maya");

        auth.register(session, "Maya", email, PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Maya"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void register_withoutCsrfToken_returns403() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Maya", uniqueEmail("Maya"), PASSWORD)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void register_withInvalidCsrfToken_returns403() throws Exception {
        auth.csrfToken(session); // the session has a real token...

        mockMvc.perform(post("/api/auth/register")
                        .session(session)
                        .header(CSRF_HEADER, "not-the-real-token") // ...but we send a fake one
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerJson("Maya", uniqueEmail("Maya"), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    static Stream<Arguments> invalidRegistrations() {
        return Stream.of(
                Arguments.of("blank name", "   ", uniqueEmail("x"), PASSWORD),
                Arguments.of("invalid email", "Maya", "not-an-email", PASSWORD),
                Arguments.of("password too short", "Maya", uniqueEmail("x"), "short"),
                Arguments.of("password over 72 bytes", "Maya", uniqueEmail("x"), "א".repeat(37))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidRegistrations")
    void register_withInvalidInput_returns400(
            String caseName, String name, String email, String password) throws Exception {

        auth.register(session, name, email, password)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void register_duplicateEmailAfterNormalization_returns409() throws Exception {
        String email = uniqueEmail("Maya");
        auth.register(session, "Maya", email, PASSWORD).andExpect(status().isCreated());

        String sameEmailDifferentCase = "  " + email.toUpperCase() + " ";

        auth.register(new MockHttpSession(), "Maya Again", sameEmailDifferentCase, PASSWORD)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_REGISTERED"));
    }

    @Test
    void register_doesNotLogTheManagerIn() throws Exception {
        auth.register(session, "Maya", uniqueEmail("Maya"), PASSWORD)
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------------
    // Login
    // ---------------------------------------------------------------

    @Test
    void login_withValidCredentials_returnsUser_andMeWorks() throws Exception {
        String email = uniqueEmail("Maya");
        auth.register(session, "Maya", email, PASSWORD);

        auth.login(session, "  " + email.toUpperCase(), PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.name").value("Maya"));
    }

    @Test
    void login_wrongPasswordAndUnknownEmail_lookIdentical() throws Exception {
        String email = uniqueEmail("Maya");
        auth.register(session, "Maya", email, PASSWORD);

        String wrongPassword = auth.login(new MockHttpSession(), email, "wrong password!!")
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        String unknownEmail = auth.login(new MockHttpSession(), uniqueEmail("Ghost"), "wrong password!!")
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        // Same body: an attacker cannot learn which emails are registered.
        assertEquals(wrongPassword, unknownEmail);
    }

    @Test
    void login_withoutCsrfToken_returns403() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(uniqueEmail("Maya"), PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void login_rotatesSessionId() throws Exception {
        String email = uniqueEmail("Maya");
        auth.register(session, "Maya", email, PASSWORD);
        String idBeforeLogin = session.getId();

        auth.login(session, email, PASSWORD).andExpect(status().isOk());

        // Session fixation protection: an ID known before login is useless after it.
        assertNotEquals(idBeforeLogin, session.getId());
    }

    @Test
    void login_invalidatesOldCsrfToken_andFreshTokenWorks() throws Exception {
        String email = uniqueEmail("Maya");
        auth.register(session, "Maya", email, PASSWORD);
        String tokenBeforeLogin = auth.csrfToken(session);

        mockMvc.perform(post("/api/auth/login")
                        .session(session)
                        .header(CSRF_HEADER, tokenBeforeLogin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(email, PASSWORD)))
                .andExpect(status().isOk());

        // The pre-login token must no longer be accepted.
        createGuideWithToken(tokenBeforeLogin).andExpect(status().isForbidden());

        // A fresh token, fetched after login, works.
        String tokenAfterLogin = auth.csrfToken(session);
        createGuideWithToken(tokenAfterLogin).andExpect(status().isCreated());
    }

    // ---------------------------------------------------------------
    // Current user and logout
    // ---------------------------------------------------------------

    @Test
    void me_withoutAuthentication_returns401Json() throws Exception {
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void logout_withoutAuthentication_returns204() throws Exception {
        // A visitor whose Session already expired still clicks "logout".
        // Logout must succeed, so the frontend never shows an error here.
        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header(CSRF_HEADER, auth.csrfToken(session)))
                .andExpect(status().isNoContent());
    }

    @Test
    void logout_withoutCsrfToken_returns403_andSessionStaysValid() throws Exception {
        MockHttpSession maya = auth.newLoggedInManager("Maya");

        mockMvc.perform(post("/api/auth/logout").session(maya))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/auth/me").session(maya))
                .andExpect(status().isOk());
    }

    @Test
    void logout_invalidatesSession_andProtectedRequestsReturn401() throws Exception {
        MockHttpSession maya = auth.newLoggedInManager("Maya");

        mockMvc.perform(post("/api/auth/logout")
                        .session(maya)
                        .header(CSRF_HEADER, auth.csrfToken(maya)))
                .andExpect(status().isNoContent());

        assertTrue(maya.isInvalid());

        mockMvc.perform(get("/api/auth/me").session(maya))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/guides").session(maya))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void afterLogout_freshCsrfToken_allowsLoggingInAgain() throws Exception {
        String email = uniqueEmail("Maya");
        auth.register(session, "Maya", email, PASSWORD);
        auth.login(session, email, PASSWORD).andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header(CSRF_HEADER, auth.csrfToken(session)))
                .andExpect(status().isNoContent());

        MockHttpSession nextVisit = new MockHttpSession();
        auth.login(nextVisit, email, PASSWORD).andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions createGuideWithToken(String token)
            throws Exception {

        return mockMvc.perform(post("/api/guides")
                .session(session)
                .header(CSRF_HEADER, token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"CSRF test guide\"}"));
    }
}
