package com.easyguide.backend.repository;

import com.easyguide.backend.model.Guide;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GuideRepository extends JpaRepository<Guide, Long> {
    List<Guide> findByOwnerId(Long ownerId);
    Optional<Guide> findByIdAndOwnerId(Long guideId, Long ownerId);
}