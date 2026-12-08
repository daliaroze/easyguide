
package com.easyguide.backend.service;

import com.easyguide.backend.model.Guide;
import com.easyguide.backend.model.Step;
import com.easyguide.backend.repository.StepRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class StepServiceTest {

    @Mock
    private StepRepository stepRepository;

    @Mock
    private GuideService guideService;

    @InjectMocks
    private StepService stepService;

    @Test
    void createStep_whenGuideIsEmpty_shouldAssignPositionOne() {
        Long guideId = 1L;
        Long ownerId = 1L;

        Guide guide = new Guide(null, "Test Guide", "Test description");

        when(guideService.getGuideById(guideId, ownerId))
                .thenReturn(guide);

        when(stepRepository.findFirstByGuideIdOrderByPositionDesc(guideId))
                .thenReturn(Optional.empty());

        when(stepRepository.save(any(Step.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Step createdStep = stepService.createStep(
                guideId,
                ownerId,
                "First Step",
                "Test description"
        );

        assertEquals(1, createdStep.getPosition());
        verify(stepRepository).save(any(Step.class));
    }


    @Test
    void createStep_whenGuideHasSteps_shouldAppendAfterLastStep() {
        Long guideId = 1L;
        Long ownerId = 1L;

        Guide guide = new Guide(null, "Test Guide", "Test description");

        Step lastStep = new Step(
                guide,
                "Existing Step",
                "Existing description",
                3
        );

        when(guideService.getGuideById(guideId, ownerId))
                .thenReturn(guide);

        when(stepRepository.findFirstByGuideIdOrderByPositionDesc(guideId))
                .thenReturn(Optional.of(lastStep));

        when(stepRepository.save(any(Step.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Step createdStep = stepService.createStep(
                guideId,
                ownerId,
                "New Step",
                "New description"
        );

        assertEquals(4, createdStep.getPosition());
        verify(stepRepository).save(any(Step.class));
    }


    @Test
    void createStep_whenTitleIsBlank_shouldThrowException() {
        Long guideId = 1L;
        Long ownerId = 1L;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> stepService.createStep(
                        guideId,
                        ownerId,
                        "   ",
                        "Test description"
                )
        );

        assertEquals("Step title cannot be empty", exception.getMessage());

        verifyNoInteractions(stepRepository, guideService);
    }


    @Test
    void deleteStep_shouldUpdateRemainingPositions() {
        Long guideId = 1L;
        Long ownerId = 1L;
        Long stepId = 2L;

        Guide guide = new Guide(null, "Test Guide", "Test description");

        Step stepToDelete = new Step(guide, "Step B", "Description B", 2);
        Step firstStep = new Step(guide, "Step A", "Description A", 1);
        Step thirdStep = new Step(guide, "Step C", "Description C", 3);

        when(guideService.getGuideById(guideId, ownerId))
                .thenReturn(guide);

        when(stepRepository.findByIdAndGuideId(stepId, guideId))
                .thenReturn(Optional.of(stepToDelete));

        when(stepRepository.findByGuideIdOrderByPositionAsc(guideId))
                .thenReturn(List.of(firstStep, thirdStep));

        stepService.deleteStep(guideId, stepId, ownerId);

        assertEquals(1, firstStep.getPosition());
        assertEquals(2, thirdStep.getPosition());

        verify(stepRepository).delete(stepToDelete);
        verify(stepRepository).flush();
    }

    private void setStepId(Step step, Long id) {
        try {
            var idField = Step.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(step, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Failed to set step ID for test",
                    exception
            );
        }
    }


    @Test
    void reorderSteps_shouldUpdatePositionsAccordingToRequestedOrder() {
        Long guideId = 1L;
        Long ownerId = 1L;
        Guide guide = new Guide(null, "Test Guide", "Test description");

        Step stepA = new Step(guide, "Step A", null, 1);
        Step stepB = new Step(guide, "Step B", null, 2);
        Step stepC = new Step(guide, "Step C", null, 3);

        setStepId(stepA, 1L);
        setStepId(stepB, 2L);
        setStepId(stepC, 3L);

        when(guideService.getGuideById(guideId, ownerId))
                .thenReturn(guide);

        when(stepRepository.findByGuideIdOrderByPositionAsc(guideId))
                .thenReturn(List.of(stepA, stepB, stepC));

        List<Step> reorderedSteps = stepService.reorderSteps(
                guideId,
                ownerId,
                List.of(2L, 3L, 1L)
        );

        assertEquals(3, stepA.getPosition());
        assertEquals(1, stepB.getPosition());
        assertEquals(2, stepC.getPosition());

        verify(stepRepository).flush();
    }


    @Test
    void reorderSteps_whenStepDoesNotBelongToGuide_shouldThrowException() {
        Long guideId = 1L;
        Long ownerId = 1L;
        Guide guide = new Guide(null, "Test Guide", "Test description");
        Step stepA = new Step(guide, "Step A", null, 1);
        Step stepB = new Step(guide, "Step B", null, 2);
        setStepId(stepA, 1L);
        setStepId(stepB, 2L);
        when(guideService.getGuideById(guideId, ownerId))
                .thenReturn(guide);
        when(stepRepository.findByGuideIdOrderByPositionAsc(guideId))
                .thenReturn(List.of(stepA, stepB));
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> stepService.reorderSteps(
                        guideId,
                        ownerId,
                        List.of(1L, 999L)
                )
        );
        assertEquals(
                "Step does not belong to this guide",
                exception.getMessage()
        );
        assertEquals(1, stepA.getPosition());
        assertEquals(2, stepB.getPosition());
    }


}
