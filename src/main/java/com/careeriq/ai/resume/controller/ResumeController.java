package com.careeriq.ai.resume.controller;

import com.careeriq.ai.generated.api.ResumesApi;
import com.careeriq.ai.generated.model.Resume;
import com.careeriq.ai.resume.service.ResumeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class ResumeController implements ResumesApi {

    private final ResumeService resumeService;

    public ResumeController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    @Override
    public ResponseEntity<Resume> uploadResume(
            MultipartFile file) {

        Resume resume = resumeService.uploadResumeDto(file);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resume);
    }
}
