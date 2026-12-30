package com.careeriq.ai.job.service;

import com.careeriq.ai.generated.model.Job;
import com.careeriq.ai.job.entity.JobEntity;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.time.ZoneId;

@Component
public class JobMapper {

    public Job toDto(JobEntity entity) {
        Job dto = new Job();

        dto.setId(entity.getId());
        dto.setExternalJobId(entity.getExternalJobId());
        dto.setTitle(entity.getTitle());
        dto.setCompany(entity.getCompany());
        dto.setLocation(entity.getLocation());
        dto.setSource(entity.getSource());
        dto.setDescription(entity.getDescription());

        dto.setApplyUrl(URI.create(entity.getApplyUrl()));

        dto.setDiscoveredAt(
                entity.getDiscoveredAt()
                        .atZone(ZoneId.of("Asia/Kolkata"))
                        .toOffsetDateTime()
        );

        return dto;
    }
}