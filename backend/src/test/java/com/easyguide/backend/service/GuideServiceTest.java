package com.easyguide.backend.service;

import com.easyguide.backend.repository.GuideRepository;
import org.junit.jupiter.api.Test;
import com.easyguide.backend.model.User;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import com.easyguide.backend.model.Guide;
import java.util.List;
import java.util.Optional;
import com.easyguide.backend.exception.GuideNotFoundException;

import static org.junit.jupiter.api.Assertions.assertSame;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuideServiceTest {

    @Test
    void createGuide_withBlankTitle_throwsException() {
        // Arrange
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> service.createGuide(null, "   ", null)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void createGuide_withValidTitle_savesGuide() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        User owner = new User("Dana", "dana@example.com", "test-hash");

        service.createGuide(owner, "WhatsApp Guide", "How to send a photo");

        verify(repository).save(argThat(guide ->
                guide.getOwner() == owner
                        && guide.getTitle().equals("WhatsApp Guide")
                        && guide.getDescription().equals("How to send a photo")
        ));
    }

    @Test
    void getGuidesByOwner_returnsOnlyOwnersGuides() {
        // Arrange
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        Long ownerId = 1L;
        User owner = new User("Dana", "dana@example.com", "test-hash");

        Guide guide1 = new Guide(owner, "WhatsApp Guide", "Send a photo");
        Guide guide2 = new Guide(owner, "Taxi Guide", "Order a taxi");

        List<Guide> expectedGuides = List.of(guide1, guide2);
        when(repository.findByOwnerId(ownerId))
                .thenReturn(expectedGuides);
        // Act
        List<Guide> actualGuides = service.getGuidesByOwner(ownerId);
        // Assert
        assertEquals(expectedGuides, actualGuides);
        verify(repository).findByOwnerId(ownerId);
    }

    @Test
    void getGuideById_whenGuideExists_returnsGuide() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        User owner = new User("Dana", "dana@example.com", "test-hash");
        Guide guide = new Guide(owner, "WhatsApp Guide", "Send a photo");

        when(repository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(guide));

        Guide result = service.getGuideById(10L, 1L);

        assertSame(guide, result);
        verify(repository).findByIdAndOwnerId(10L, 1L);
    }

    @Test
    void getGuideById_whenGuideNotFound_throwsException() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        when(repository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GuideNotFoundException.class,
                () -> service.getGuideById(10L, 1L)
        );
    }

    @Test
    void updateGuide_withValidDetails_updatesAndSavesGuide() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        User owner = new User("Dana", "dana@example.com", "test-hash");
        Guide guide = new Guide(owner, "Old Title", "Old Description");

        when(repository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(guide));
        when(repository.save(guide)).thenReturn(guide);

        Guide result = service.updateGuide(
                10L, 1L, "New Title", "New Description"
        );

        assertSame(guide, result);
        assertEquals("New Title", result.getTitle());
        assertEquals("New Description", result.getDescription());

        verify(repository).findByIdAndOwnerId(10L, 1L);
        verify(repository).save(guide);
    }

    @Test
    void updateGuide_whenGuideNotFound_throwsException() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        when(repository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GuideNotFoundException.class,
                () -> service.updateGuide(
                        10L, 1L, "New Title", "New Description"
                )
        );

        verify(repository, never()).save(any(Guide.class));
    }

    @Test
    void deleteGuide_whenGuideExists_deletesGuide() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        User owner = new User("Dana", "dana@example.com", "test-hash");
        Guide guide = new Guide(owner, "WhatsApp Guide", "Send a photo");

        when(repository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.of(guide));

        service.deleteGuide(10L, 1L);

        verify(repository).findByIdAndOwnerId(10L, 1L);
        verify(repository).delete(guide);
    }

    @Test
    void deleteGuide_whenGuideNotFound_doesNotDelete() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        when(repository.findByIdAndOwnerId(10L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                GuideNotFoundException.class,
                () -> service.deleteGuide(10L, 1L)
        );

        verify(repository, never()).delete(any(Guide.class));
    }

    @Test
    void updateGuide_withBlankTitle_throwsException() {
        GuideRepository repository = mock(GuideRepository.class);
        GuideService service = new GuideService(repository);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.updateGuide(10L, 1L, "   ", "Description")
        );

        verifyNoInteractions(repository);
    }

}