package com.careeriq.ai.application.controller;

import com.careeriq.ai.generated.api.ApplicationsApi;

import com.careeriq.ai.generated.model.Application;
import com.careeriq.ai.generated.model.ApplicationCreateRequest;
import com.careeriq.ai.generated.model.ApplicationPage;
import com.careeriq.ai.generated.model.ApplicationStatus;

import com.careeriq.ai.application.service.ApplicationService;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApplicationController implements ApplicationsApi {

    private final ApplicationService applicationService;

    public ApplicationController(
            ApplicationService applicationService) {

        this.applicationService = applicationService;
    }

    @Override
    public ResponseEntity<Application> createApplication(
            ApplicationCreateRequest request) {

        Application application =
                applicationService.createApplicationDto(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(application);
    }

    @Override
    public ResponseEntity<ApplicationPage> listApplications(
            ApplicationStatus status,
            Integer page,
            Integer size) {

        ApplicationPage result =
                applicationService.listApplications(
                        status,
                        page,
                        size
                );

        return ResponseEntity.ok(result);
    }
}