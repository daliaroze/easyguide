package com.easyguide.backend.controller;

import com.easyguide.backend.dto.CreateGuideRequest;
import com.easyguide.backend.dto.GuideResponse;
import com.easyguide.backend.model.Guide;
import com.easyguide.backend.model.User;
import com.easyguide.backend.repository.UserRepository;
import com.easyguide.backend.security.CurrentUserProvider;
import com.easyguide.backend.service.GuideService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.easyguide.backend.dto.UpdateGuideRequest;

import java.util.List;

@RestController
@RequestMapping("/api/guides")

public class GuideController {

    private final GuideService guideService;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    public GuideController(
            GuideService guideService,
            UserRepository userRepository,
            CurrentUserProvider currentUserProvider
    ) {
        this.guideService = guideService;
        this.userRepository = userRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GuideResponse createGuide(
            @Valid @RequestBody CreateGuideRequest request
    ) {
        Long userId = currentUserProvider.getCurrentUserId();

        User owner = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("Current user not found"));

        Guide guide = guideService.createGuide(
                owner,
                request.title(),
                request.description()
        );

        return toResponse(guide);
    }

    @GetMapping
    public List<GuideResponse> getGuides() {
        Long userId = currentUserProvider.getCurrentUserId();
        return guideService.getGuidesByOwner(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public GuideResponse getGuide(@PathVariable Long id) {
        Long userId = currentUserProvider.getCurrentUserId();
        Guide guide = guideService.getGuideById(id, userId);
        return toResponse(guide);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGuide(@PathVariable Long id) {
        Long userId = currentUserProvider.getCurrentUserId();

        guideService.deleteGuide(id, userId);
    }
    @PutMapping("/{id}")
    public GuideResponse updateGuide(
            @PathVariable Long id,
            @Valid @RequestBody UpdateGuideRequest request
    ) {
        Long userId = currentUserProvider.getCurrentUserId();

        Guide updatedGuide = guideService.updateGuide(
                id,
                userId,
                request.title(),
                request.description()
        );

        return toResponse(updatedGuide);
    }

    private GuideResponse toResponse(Guide guide) {
        return new GuideResponse(
                guide.getId(),
                guide.getTitle(),
                guide.getDescription(),
                guide.getCreatedAt(),
                guide.getUpdatedAt()
        );
    }
}
