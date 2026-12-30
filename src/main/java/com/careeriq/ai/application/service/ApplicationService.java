package com.careeriq.ai.application.service;

import com.careeriq.ai.application.entity.ApplicationEntity;
import com.careeriq.ai.application.repository.ApplicationRepository;

import com.careeriq.ai.job.entity.JobEntity;
import com.careeriq.ai.job.service.JobService;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobService jobService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            JobService jobService) {

        this.applicationRepository = applicationRepository;
        this.jobService = jobService;
    }

    public ApplicationEntity createApplication(
            Long jobId,
            ApplicationEntity.ApplicationStatus status,
            String notes) {

        JobEntity job = jobService.getJobById(jobId);

        ApplicationEntity application =
                new ApplicationEntity();

        application.setJob(job);
        application.setStatus(status);
        application.setNotes(notes);

        if (status == ApplicationEntity.ApplicationStatus.APPLIED) {
            application.setAppliedAt(
                    java.time.LocalDateTime.now());
        }

        return applicationRepository.save(application);
    }

    public List<ApplicationEntity> getApplications() {
        return applicationRepository.findAll();
    }

    public com.careeriq.ai.generated.model.Application createApplicationDto(
            com.careeriq.ai.generated.model.ApplicationCreateRequest request) {

        var job = jobService.getJobById(request.getJobId());

        var entity = new ApplicationEntity();

        entity.setJob(job);

        entity.setStatus(
                ApplicationEntity.ApplicationStatus.valueOf(
                        request.getStatus().name()
                )
        );

        entity.setNotes(request.getNotes());

        if (request.getAppliedAt() != null) {
            entity.setAppliedAt(
                    request.getAppliedAt()
                            .atZoneSameInstant(
                                    java.time.ZoneId.of("Asia/Kolkata")
                            )
                            .toLocalDateTime()
            );
        }

        if (entity.getStatus()
                == ApplicationEntity.ApplicationStatus.APPLIED
                && entity.getAppliedAt() == null) {

            entity.setAppliedAt(java.time.LocalDateTime.now());
        }

        var saved = applicationRepository.save(entity);

        return toDto(saved);
    }

    public com.careeriq.ai.generated.model.ApplicationPage listApplications(
            com.careeriq.ai.generated.model.ApplicationStatus status,
            Integer page,
            Integer size) {

        int pageNumber = page == null ? 0 : page;
        int pageSize = size == null ? 20 : size;

        if (pageNumber < 0 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters");
        }

        var pageable = org.springframework.data.domain.PageRequest.of(
                pageNumber,
                pageSize,
                org.springframework.data.domain.Sort
                        .by("createdAt")
                        .descending()
        );

        var applications = applicationRepository.findAll(pageable);

        var content = applications.getContent()
                .stream()
                .filter(application ->
                        status == null
                                || application.getStatus().name()
                                .equals(status.name()))
                .map(this::toDto)
                .toList();

        var response =
                new com.careeriq.ai.generated.model.ApplicationPage();

        response.setContent(content);
        response.setPage(pageNumber);
        response.setSize(pageSize);
        response.setTotalElements(
                applications.getTotalElements());
        response.setTotalPages(
                applications.getTotalPages());

        return response;
    }


    private com.careeriq.ai.generated.model.Application toDto(
            ApplicationEntity entity) {

        var dto =
                new com.careeriq.ai.generated.model.Application();

        dto.setId(entity.getId());
        dto.setJobId(entity.getJob().getId());

        dto.setStatus(
                com.careeriq.ai.generated.model.ApplicationStatus.valueOf(
                        entity.getStatus().name()
                )
        );

        dto.setNotes(entity.getNotes());

        if (entity.getAppliedAt() != null) {
            dto.setAppliedAt(
                    entity.getAppliedAt()
                            .atZone(java.time.ZoneId.of("Asia/Kolkata"))
                            .toOffsetDateTime()
            );
        }

        if (entity.getCreatedAt() != null) {
            dto.setCreatedAt(
                    entity.getCreatedAt()
                            .atZone(java.time.ZoneId.of("Asia/Kolkata"))
                            .toOffsetDateTime()
            );
        }

        return dto;
    }
}