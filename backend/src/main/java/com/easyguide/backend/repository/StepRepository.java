package com.easyguide.backend.repository;

import com.easyguide.backend.model.Step;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StepRepository extends JpaRepository<Step, Long> {

    List<Step> findByGuideIdOrderByPositionAsc(Long guideId);

    Optional<Step> findFirstByGuideIdOrderByPositionDesc(Long guideId);

    Optional<Step> findByIdAndGuideId(Long stepId, Long guideId);
}