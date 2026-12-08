package com.easyguide.backend.service;

import com.easyguide.backend.model.Guide;
import com.easyguide.backend.model.Step;
import com.easyguide.backend.repository.StepRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.easyguide.backend.exception.StepNotFoundException;

@Service
public class StepService {

    private final StepRepository stepRepository;
    private final GuideService guideService;

    public StepService(StepRepository stepRepository, GuideService guideService) {
        this.stepRepository = stepRepository;
        this.guideService = guideService;
    }

    @Transactional
    public Step createStep(Long guideId, Long ownerId,
                           String title, String description) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Step title cannot be empty");
        }

        Guide guide = guideService.getGuideById(guideId, ownerId);

        int nextPosition = stepRepository
                .findFirstByGuideIdOrderByPositionDesc(guideId)
                .map(lastStep -> lastStep.getPosition() + 1)
                .orElse(1);

        Step step = new Step(guide, title, description, nextPosition);

        return stepRepository.save(step);
    }

    @Transactional(readOnly = true)
    public List<Step> getStepsByGuide(Long guideId, Long ownerId) {

        guideService.getGuideById(guideId, ownerId);

        return stepRepository.findByGuideIdOrderByPositionAsc(guideId);
    }

    @Transactional
    public Step updateStep(Long guideId, Long stepId, Long ownerId,
                           String title, String description) {

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Step title cannot be empty");
        }

        guideService.getGuideById(guideId, ownerId);

        Step step = stepRepository.findByIdAndGuideId(stepId, guideId)
                .orElseThrow(() -> new StepNotFoundException("Step not found"));

        step.updateDetails(title, description);

        return stepRepository.save(step);
    }

    @Transactional
    public void deleteStep(Long guideId, Long stepId, Long ownerId) {

        // Verify that the guide belongs to the current user
        guideService.getGuideById(guideId, ownerId);

        // Find the step within this guide
        Step step = stepRepository.findByIdAndGuideId(stepId, guideId)
                .orElseThrow(() -> new StepNotFoundException("Step not found"));

        // Delete the step
        stepRepository.delete(step);
        stepRepository.flush();

        // Retrieve the remaining steps in order
        List<Step> remainingSteps =
                stepRepository.findByGuideIdOrderByPositionAsc(guideId);

        // Assign consecutive positions starting from 1
        for (int i = 0; i < remainingSteps.size(); i++) {
            remainingSteps.get(i).updatePosition(i + 1);
        }
    }

    @Transactional
    public List<Step> reorderSteps(Long guideId, Long ownerId, List<Long> stepIds) {

        // Verify that the guide belongs to the current user
        guideService.getGuideById(guideId, ownerId);

        if (stepIds == null) {
            throw new IllegalArgumentException("Step IDs cannot be null");
        }

        List<Step> existingSteps =
                stepRepository.findByGuideIdOrderByPositionAsc(guideId);

        if (stepIds.size() != existingSteps.size()) {
            throw new IllegalArgumentException(
                    "Step IDs must include all steps in the guide");
        }

        Set<Long> uniqueIds = new HashSet<>(stepIds);

        if (uniqueIds.size() != stepIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate step IDs are not allowed");
        }

        Map<Long, Step> stepsById = new HashMap<>();

        for (Step step : existingSteps) {
            stepsById.put(step.getId(), step);
        }

        for (int i = 0; i < stepIds.size(); i++) {
            Step step = stepsById.get(stepIds.get(i));

            if (step == null) {
                throw new IllegalArgumentException(
                        "Step does not belong to this guide");
            }

            step.updatePosition(i + 1);
        }

        stepRepository.flush();

        return stepRepository.findByGuideIdOrderByPositionAsc(guideId);
    }
}