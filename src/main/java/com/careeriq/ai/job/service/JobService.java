package com.careeriq.ai.job.service;

import com.careeriq.ai.generated.model.Job;
import com.careeriq.ai.generated.model.JobPage;
import com.careeriq.ai.generated.model.ApplicationStatus;

import com.careeriq.ai.job.entity.JobEntity;
import com.careeriq.ai.job.repository.JobRepository;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.ZoneOffset;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public JobPage listJobs(
            String keyword,
            String location,
            ApplicationStatus status,
            Integer page,
            Integer size) {

        int pageNumber = page == null ? 0 : page;
        int pageSize = size == null ? 20 : size;

        if (pageNumber < 0 || pageSize < 1 || pageSize > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid pagination parameters");
        }

        Pageable pageable = PageRequest.of(
                pageNumber,
                pageSize,
                Sort.by("discoveredAt").descending()
        );

        Page<JobEntity> jobs =
                jobRepository.findAll(pageable);

        List<Job> content = jobs.getContent()
                .stream()
                .filter(job -> matches(job, keyword, location))
                .map(this::toDto)
                .toList();

        JobPage response = new JobPage();

        response.setContent(content);
        response.setPage(pageNumber);
        response.setSize(pageSize);
        response.setTotalElements(jobs.getTotalElements());
        response.setTotalPages(jobs.getTotalPages());

        return response;
    }

    private boolean matches(
            JobEntity job,
            String keyword,
            String location) {

        boolean keywordMatches =
                keyword == null || keyword.isBlank()
                        || job.getTitle().toLowerCase()
                        .contains(keyword.toLowerCase());

        boolean locationMatches =
                location == null || location.isBlank()
                        || (job.getLocation() != null
                        && job.getLocation().toLowerCase()
                        .contains(location.toLowerCase()));

        return keywordMatches && locationMatches;
    }

    public Job getJobDtoById(Long id) {

        JobEntity entity = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found: " + id));

        return toDto(entity);
    }

    public JobEntity getJobById(Long id) {

        return jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Job not found: " + id));
    }

    private Job toDto(JobEntity entity) {

        Job dto = new Job();

        dto.setId(entity.getId());
        dto.setExternalJobId(entity.getExternalJobId());
        dto.setTitle(entity.getTitle());
        dto.setCompany(entity.getCompany());
        dto.setLocation(entity.getLocation());
        dto.setSource(entity.getSource());
        dto.setDescription(entity.getDescription());

        if (entity.getApplyUrl() != null) {
            dto.setApplyUrl(
                    java.net.URI.create(entity.getApplyUrl()));
        }

        if (entity.getDiscoveredAt() != null) {
            dto.setDiscoveredAt(
                    entity.getDiscoveredAt()
                            .atOffset(ZoneOffset.UTC));
        }

        return dto;
    }
}