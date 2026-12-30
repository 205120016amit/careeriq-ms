package com.careeriq.ai.job.repository;

import com.careeriq.ai.job.entity.JobEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobRepository
        extends JpaRepository<JobEntity, Long>,
        JpaSpecificationExecutor<JobEntity> {

    boolean existsByExternalJobId(String externalJobId);
}