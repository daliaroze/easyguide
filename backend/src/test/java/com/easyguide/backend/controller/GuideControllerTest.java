package com.easyguide.backend.controller;

import com.easyguide.backend.model.Guide;
import com.easyguide.backend.model.User;
import com.easyguide.backend.repository.UserRepository;
import com.easyguide.backend.security.CurrentUserProvider;
import com.easyguide.backend.service.GuideService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class GuideControllerTest {

    @Mock
    private GuideService guideService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CurrentUserProvider currentUserProvider;
    @InjectMocks
    private GuideController guideController;
    private User testUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser = new User(
                "Test User",
                "test@example.com",
                "test-password-hash"
        );
    }

    @Test
    void createGuide_returnsCreatedGuide() {
        Long userId = 1L;

        when(currentUserProvider.getCurrentUserId()).thenReturn(userId);
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(testUser));

        Guide guide = new Guide(
                testUser,
                "My First Guide",
                "Testing guide creation"
        );

        when(guideService.createGuide(
                testUser,
                "My First Guide",
                "Testing guide creation"
        )).thenReturn(guide);

        var request = new com.easyguide.backend.dto.CreateGuideRequest(
                "My First Guide",
                "Testing guide creation"
        );

        var response = guideController.createGuide(request);

        assertEquals("My First Guide", response.title());
        assertEquals("Testing guide creation", response.description());

        verify(guideService).createGuide(
                testUser,
                "My First Guide",
                "Testing guide creation"
        );
    }

    @Test
    void createGuide_returnsHttp201() throws Exception {
        Long userId = 1L;

        when(currentUserProvider.getCurrentUserId())
                .thenReturn(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(testUser));

        Guide guide = new Guide(
                testUser,
                "WhatsApp Guide",
                "For beginners"
        );

        when(guideService.createGuide(
                testUser,
                "WhatsApp Guide",
                "For beginners"
        )).thenReturn(guide);

        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(guideController)
                .build();

        mockMvc.perform(post("/api/guides")
                        .contentType("application/json")
                        .content("""
                            {
                                "title": "WhatsApp Guide",
                                "description": "For beginners"
                            }
                            """))
                .andExpect(status().isCreated());
    }

    @Test
    void createGuide_withEmptyTitle_returnsHttp400() throws Exception {
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(guideController)
                .build();

        mockMvc.perform(post("/api/guides")
                        .contentType("application/json")
                        .content("""
                            {
                                "title": "",
                                "description": "For beginners"
                            }
                            """))
                .andExpect(status().isBadRequest());
    }
}