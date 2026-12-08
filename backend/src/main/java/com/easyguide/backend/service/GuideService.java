package com.easyguide.backend.service;

import com.easyguide.backend.model.Guide;
import com.easyguide.backend.model.User;
import com.easyguide.backend.repository.GuideRepository;
import org.springframework.stereotype.Service;
import java.util.NoSuchElementException;
import java.util.List;
import com.easyguide.backend.exception.GuideNotFoundException;

@Service
public class GuideService {

    private final GuideRepository guideRepository;

    public GuideService(GuideRepository guideRepository) {
        this.guideRepository = guideRepository;
    }

    public Guide createGuide(User owner, String title, String description) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Guide title cannot be empty");
        }

        Guide guide = new Guide(owner, title, description);
        return guideRepository.save(guide);
    }

    public List<Guide> getGuidesByOwner(Long ownerId) {
        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null");
        }

        return guideRepository.findByOwnerId(ownerId);
    }

    public Guide getGuideById(Long guideId, Long ownerId) {
        if (guideId == null || ownerId == null) {
            throw new IllegalArgumentException(
                    "Guide ID and Owner ID cannot be null"
            );
        }

        return guideRepository.findByIdAndOwnerId(guideId, ownerId)
                .orElseThrow(() ->
                        new GuideNotFoundException("Guide not found")
                );
    }

    public Guide updateGuide(Long guideId, Long ownerId, String title, String description) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Guide title cannot be empty");
        }

        Guide guide = getGuideById(guideId, ownerId);
        guide.updateDetails(title, description);

        return guideRepository.save(guide);
    }

    public void deleteGuide(Long guideId, Long ownerId) {
        Guide guide = getGuideById(guideId, ownerId);
        guideRepository.delete(guide);
    }

}