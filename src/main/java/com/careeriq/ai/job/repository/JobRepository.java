package com.careeriq.ai.job.repository;

import com.careeriq.ai.job.entity.JobEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobRepository
        extends JpaRepository<JobEntity, Long> {

    boolean existsByExternalJobId(String externalJobId);
}