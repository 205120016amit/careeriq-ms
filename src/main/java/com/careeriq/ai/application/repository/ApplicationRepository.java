package com.careeriq.ai.application.repository;

import com.careeriq.ai.application.entity.ApplicationEntity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository
        extends JpaRepository<ApplicationEntity, Long> {
}