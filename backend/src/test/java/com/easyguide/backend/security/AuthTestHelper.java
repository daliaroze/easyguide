package com.easyguide.backend.security;

import com.jayway.jsonpath.JsonPath;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Small helper for security integration tests.
 *
 * Each MockHttpSession plays the role of one browser: it carries the
 * server-side session (authentication + CSRF token) between requests.
 * CSRF tokens are always obtained from the real /api/auth/csrf endpoint,
 * exactly as the React frontend will do it.
 */
class AuthTestHelper {

    static final String PASSWORD = "correct horse battery";
    static final String CSRF_HEADER = "X-CSRF-TOKEN";

    private final MockMvc mockMvc;

    AuthTestHelper(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    /** A unique email per call, so tests never collide with existing data. */
    static String uniqueEmail(String name) {
        return name.toLowerCase() + "-" + UUID.randomUUID() + "@test.easyguide";
    }

    String csrfToken(MockHttpSession session) throws Exception {
        String body = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return JsonPath.read(body, "$.token");
    }

    ResultActions register(MockHttpSession session, String name, String email, String password)
            throws Exception {

        return mockMvc.perform(post("/api/auth/register")
                .session(session)
                .header(CSRF_HEADER, csrfToken(session))
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerJson(name, email, password)));
    }

    ResultActions login(MockHttpSession session, String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                .session(session)
                .header(CSRF_HEADER, csrfToken(session))
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, password)));
    }

    /** Registers a brand-new manager, logs in, and returns the logged-in session. */
    MockHttpSession newLoggedInManager(String name) throws Exception {
        String email = uniqueEmail(name);
        MockHttpSession session = new MockHttpSession();

        register(session, name, email, PASSWORD).andExpect(status().isCreated());
        login(session, email, PASSWORD).andExpect(status().isOk());

        return session;
    }

    Long createGuide(MockHttpSession session, String title) throws Exception {
        String body = mockMvc.perform(post("/api/guides")
                        .session(session)
                        .header(CSRF_HEADER, csrfToken(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\",\"description\":\"test\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    Long createStep(MockHttpSession session, Long guideId, String title) throws Exception {
        String body = mockMvc.perform(post("/api/guides/{guideId}/steps", guideId)
                        .session(session)
                        .header(CSRF_HEADER, csrfToken(session))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"" + title + "\"}"))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    static String registerJson(String name, String email, String password) {
        return """
                {"name": "%s", "email": "%s", "password": "%s"}
                """.formatted(name, email, password);
    }

    static String loginJson(String email, String password) {
        return """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);
    }
}
