package com.easyguide.backend.controller;

import com.easyguide.backend.dto.CreateStepRequest;
import com.easyguide.backend.dto.StepResponse;
import com.easyguide.backend.model.Step;
import com.easyguide.backend.security.CurrentUserProvider;
import com.easyguide.backend.service.StepService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.easyguide.backend.dto.UpdateStepRequest;
import com.easyguide.backend.dto.ReorderStepsRequest;

@RestController
@RequestMapping("/api/guides/{guideId}/steps")

public class StepController {

    private final StepService stepService;
    private final CurrentUserProvider currentUserProvider;

    public StepController(
            StepService stepService,
            CurrentUserProvider currentUserProvider) {

        this.stepService = stepService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StepResponse createStep(
            @PathVariable Long guideId,
            @Valid @RequestBody CreateStepRequest request) {

        Long ownerId = currentUserProvider.getCurrentUserId();

        Step step = stepService.createStep(
                guideId,
                ownerId,
                request.title(),
                request.description()
        );

        return toResponse(step);
    }

    @GetMapping
    public List<StepResponse> getSteps(@PathVariable Long guideId) {

        Long ownerId = currentUserProvider.getCurrentUserId();

        return stepService.getStepsByGuide(guideId, ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PutMapping("/{stepId}")
    public StepResponse updateStep(
            @PathVariable Long guideId,
            @PathVariable Long stepId,
            @Valid @RequestBody UpdateStepRequest request) {

        Long ownerId = currentUserProvider.getCurrentUserId();

        Step updatedStep = stepService.updateStep(
                guideId,
                stepId,
                ownerId,
                request.title(),
                request.description()
        );

        return toResponse(updatedStep);
    }

    @DeleteMapping("/{stepId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStep(
            @PathVariable Long guideId,
            @PathVariable Long stepId) {

        Long ownerId = currentUserProvider.getCurrentUserId();

        stepService.deleteStep(guideId, stepId, ownerId);
    }

    @PutMapping("/order")
    public List<StepResponse> reorderSteps(
            @PathVariable Long guideId,
            @Valid @RequestBody ReorderStepsRequest request) {

        Long ownerId = currentUserProvider.getCurrentUserId();

        return stepService.reorderSteps(
                        guideId,
                        ownerId,
                        request.stepIds()
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }



    private StepResponse toResponse(Step step) {
        return new StepResponse(
                step.getId(),
                step.getGuide().getId(),
                step.getTitle(),
                step.getDescription(),
                step.getPosition()
        );
    }
}
