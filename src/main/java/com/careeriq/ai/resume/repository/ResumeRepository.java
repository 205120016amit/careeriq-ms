package com.careeriq.ai.resume.repository;

import com.careeriq.ai.resume.entity.ResumeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResumeRepository
        extends JpaRepository<ResumeEntity, Long> {
}