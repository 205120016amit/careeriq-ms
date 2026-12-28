package com.careeriq.ai.job.controller;

import com.careeriq.ai.generated.api.JobsApi;
import com.careeriq.ai.generated.model.*;

import com.careeriq.ai.job.service.JobDiscoveryService;
import com.careeriq.ai.job.service.JobService;
import com.careeriq.ai.job.service.JobExcelService;

import jakarta.inject.Inject;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobController implements JobsApi {

    private final JobDiscoveryService discoveryService;
    private final JobService jobService;
    private final JobExcelService excelService;

    public JobController(
            JobDiscoveryService discoveryService,
            JobService jobService,
            JobExcelService excelService) {

        this.discoveryService = discoveryService;
        this.jobService = jobService;
        this.excelService = excelService;
    }

    @Override
    public ResponseEntity<DiscoveryResult> discoverJobs(
            JobDiscoveryRequest request) {

        DiscoveryResult result =
                discoveryService.discoverJobs(request);

        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<JobPage> listJobs(
            String keyword,
            String location,
            ApplicationStatus status,
            Integer page,
            Integer size) {

        JobPage result = jobService.listJobs(
                keyword, location, status, page, size);

        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<Job> getJobById(Long id) {

        Job job = jobService.getJobDtoById(id);

        return ResponseEntity.ok(job);
    }

    @Override
    public ResponseEntity<Resource> exportJobs() {

        byte[] excel = excelService.exportJobs();

        ByteArrayResource resource =
                new ByteArrayResource(excel);

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=careeriq-jobs.xlsx"
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .contentLength(excel.length)
                .body(resource);
    }
}