package com.careeriq.ai.ai.controller;

import com.careeriq.ai.generated.api.AiApi;

import com.careeriq.ai.generated.model.*;

import com.careeriq.ai.ai.service.AiService;
//import jakarta.inject.Inject;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AiController implements AiApi {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @Override
    public ResponseEntity<MatchResult> matchResumeToJob(
            Long id,
            MatchRequest request) {

        MatchResult result = aiService.matchResumeToJob(
                id,
                request.getResumeId()
        );

        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<ResumeImproveResult> improveResume(
            ResumeImproveRequest request) {

        ResumeImproveResult result =
                aiService.improveResume(request);

        return ResponseEntity.ok(result);
    }

    @Override
    public ResponseEntity<InterviewResult> generateInterviewQuestions(
            InterviewRequest request) {

        InterviewResult result =
                aiService.generateInterviewQuestions(request);

        return ResponseEntity.ok(result);
    }
}