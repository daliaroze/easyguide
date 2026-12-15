package com.easyguide.backend.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static com.easyguide.backend.security.AuthTestHelper.CSRF_HEADER;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Authorization tests with two real, independently logged-in managers.
 *
 * Maya owns a guide with two steps. Dana is a different manager.
 * Every attempt by Dana to touch Maya's data must return 404
 * (not 403), so Dana cannot even learn that the guide exists.
 * After each failed attempt we verify, as Maya, that nothing changed.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthorizationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private AuthTestHelper auth;

    private MockHttpSession maya;
    private MockHttpSession dana;
    private Long mayaGuideId;
    private Long mayaStep1;
    private Long mayaStep2;

    @BeforeEach
    void setUp() throws Exception {
        auth = new AuthTestHelper(mockMvc);

        maya = auth.newLoggedInManager("Maya");
        dana = auth.newLoggedInManager("Dana");

        mayaGuideId = auth.createGuide(maya, "Maya private guide");
        mayaStep1 = auth.createStep(maya, mayaGuideId, "Step one");
        mayaStep2 = auth.createStep(maya, mayaGuideId, "Step two");
    }

    // ---------------------------------------------------------------
    // Unauthenticated access
    // ---------------------------------------------------------------

    @Test
    void anonymousGetRequests_return401() throws Exception {
        MockHttpSession anonymous = new MockHttpSession();

        mockMvc.perform(get("/api/guides").session(anonymous))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/guides/{id}", mayaGuideId).session(anonymous))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/guides/{id}/steps", mayaGuideId).session(anonymous))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anonymousPostWithoutCsrf_returns403_becauseCsrfFilterRunsFirst() throws Exception {
        // The CsrfFilter runs before the authorization check, so an
        // anonymous POST without a token is rejected with 403, not 401.
        mockMvc.perform(post("/api/guides")
                        .session(new MockHttpSession())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousPostWithValidCsrf_returns401() throws Exception {
        MockHttpSession anonymous = new MockHttpSession();

        mockMvc.perform(post("/api/guides")
                        .session(anonymous)
                        .header(CSRF_HEADER, auth.csrfToken(anonymous))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"x\"}"))
                .andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------------
    // Guide ownership
    // ---------------------------------------------------------------

    @Test
    void eachManagerSeesOnlyTheirOwnGuides() throws Exception {
        Long danaGuideId = auth.createGuide(dana, "Dana guide");

        mockMvc.perform(get("/api/guides").session(maya))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(mayaGuideId.intValue())))
                .andExpect(jsonPath("$[*].id", not(hasItem(danaGuideId.intValue()))));

        mockMvc.perform(get("/api/guides").session(dana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem(danaGuideId.intValue())))
                .andExpect(jsonPath("$[*].id", not(hasItem(mayaGuideId.intValue()))));
    }

    @Test
    void otherManager_cannotReadGuide() throws Exception {
        mockMvc.perform(get("/api/guides/{id}", mayaGuideId).session(dana))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("GUIDE_NOT_FOUND"));
    }

    @Test
    void otherManager_cannotUpdateGuide() throws Exception {
        mockMvc.perform(put("/api/guides/{id}", mayaGuideId)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hacked\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/guides/{id}", mayaGuideId).session(maya))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Maya private guide"));
    }

    @Test
    void otherManager_cannotDeleteGuide() throws Exception {
        mockMvc.perform(delete("/api/guides/{id}", mayaGuideId)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana)))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/guides/{id}", mayaGuideId).session(maya))
                .andExpect(status().isOk());
    }

    @Test
    void missingAndForeignGuide_returnTheSameResponse() throws Exception {
        String foreign = mockMvc.perform(get("/api/guides/{id}", mayaGuideId).session(dana))
                .andExpect(status().isNotFound())
                .andReturn().getResponse().getContentAsString();

        String missing = mockMvc.perform(get("/api/guides/{id}", Long.MAX_VALUE).session(dana))
                .andExpect(status().isNotFound())
                .andReturn().getResponse().getContentAsString();

        org.junit.jupiter.api.Assertions.assertEquals(missing, foreign);
    }

    // ---------------------------------------------------------------
    // Step ownership (derived from the parent guide)
    // ---------------------------------------------------------------

    @Test
    void otherManager_cannotListSteps() throws Exception {
        mockMvc.perform(get("/api/guides/{id}/steps", mayaGuideId).session(dana))
                .andExpect(status().isNotFound());
    }

    @Test
    void otherManager_cannotCreateStep() throws Exception {
        mockMvc.perform(post("/api/guides/{id}/steps", mayaGuideId)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Injected step\"}"))
                .andExpect(status().isNotFound());

        assertMayaStepsUnchanged();
    }

    @Test
    void otherManager_cannotUpdateStep() throws Exception {
        mockMvc.perform(put("/api/guides/{g}/steps/{s}", mayaGuideId, mayaStep1)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hacked\"}"))
                .andExpect(status().isNotFound());

        assertMayaStepsUnchanged();
    }

    @Test
    void otherManager_cannotDeleteStep() throws Exception {
        mockMvc.perform(delete("/api/guides/{g}/steps/{s}", mayaGuideId, mayaStep1)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana)))
                .andExpect(status().isNotFound());

        assertMayaStepsUnchanged();
    }

    @Test
    void otherManager_cannotReorderSteps() throws Exception {
        mockMvc.perform(put("/api/guides/{g}/steps/order", mayaGuideId)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stepIds\":[" + mayaStep2 + "," + mayaStep1 + "]}"))
                .andExpect(status().isNotFound());

        assertMayaStepsUnchanged();
    }

    @Test
    void foreignStep_cannotBeReachedThroughOwnGuidePath() throws Exception {
        // Dana owns a guide, and puts Maya's step ID in the URL of her own guide.
        Long danaGuideId = auth.createGuide(dana, "Dana guide");

        mockMvc.perform(put("/api/guides/{g}/steps/{s}", danaGuideId, mayaStep1)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hacked\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("STEP_NOT_FOUND"));

        mockMvc.perform(delete("/api/guides/{g}/steps/{s}", danaGuideId, mayaStep1)
                        .session(dana)
                        .header(CSRF_HEADER, auth.csrfToken(dana)))
                .andExpect(status().isNotFound());

        assertMayaStepsUnchanged();
    }

    @Test
    void owner_canStillManageOwnSteps() throws Exception {
        // Sanity check: the rules above block others, not the owner.
        mockMvc.perform(put("/api/guides/{g}/steps/order", mayaGuideId)
                        .session(maya)
                        .header(CSRF_HEADER, auth.csrfToken(maya))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"stepIds\":[" + mayaStep2 + "," + mayaStep1 + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(mayaStep2.intValue()))
                .andExpect(jsonPath("$[0].position").value(1));
    }

    private void assertMayaStepsUnchanged() throws Exception {
        mockMvc.perform(get("/api/guides/{id}/steps", mayaGuideId).session(maya))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(mayaStep1.intValue()))
                .andExpect(jsonPath("$[0].title").value("Step one"))
                .andExpect(jsonPath("$[0].position").value(1))
                .andExpect(jsonPath("$[1].id").value(mayaStep2.intValue()))
                .andExpect(jsonPath("$[1].title").value("Step two"))
                .andExpect(jsonPath("$[1].position").value(2));
    }
}
