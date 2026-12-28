package com.careeriq.ai.job.service;

import com.careeriq.ai.generated.model.DiscoveryResult;
import com.careeriq.ai.generated.model.JobDiscoveryRequest;
import com.careeriq.ai.job.entity.JobEntity;
import com.careeriq.ai.job.repository.JobRepository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class JobDiscoveryService {

    private final JobRepository jobRepository;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${adzuna.app-id}")
    private String appId;

    @Value("${adzuna.app-key}")
    private String appKey;

    @Value("${adzuna.country}")
    private String country;

    public JobDiscoveryService(
            JobRepository jobRepository,
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${adzuna.base-url}") String baseUrl) {

        this.jobRepository = jobRepository;
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
        this.objectMapper = objectMapper;
    }

    public DiscoveryResult discoverJobs(
            JobDiscoveryRequest request) {

        String keyword = request.getKeyword();
        String location = request.getLocation();

        Integer limit = request.getLimit();

        if (limit == null) {
            limit = 20;
        }

        String response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/jobs/{country}/search/1")
                        .queryParam("app_id", appId)
                        .queryParam("app_key", appKey)
                        .queryParam("what", keyword)
                        .queryParam(
                                "where",
                                location == null ? "" : location
                        )
                        .queryParam("results_per_page", limit)
                        .build(country))
                .retrieve()
                .body(String.class);

        int foundCount = 0;
        int savedCount = 0;
        int duplicateCount = 0;

        try {

            JsonNode root = objectMapper.readTree(response);
            JsonNode results = root.path("results");

            if (!results.isArray()) {
                throw new IllegalStateException(
                        "Invalid job search response");
            }

            for (JsonNode result : results) {

                foundCount++;

                String externalId =
                        "ADZUNA_" + result.path("id").asText();

                if (jobRepository.existsByExternalJobId(
                        externalId)) {

                    duplicateCount++;
                    continue;
                }

                String applyUrl =
                        result.path("redirect_url").asText();

                if (!applyUrl.startsWith("https://")) {
                    continue;
                }

                JobEntity job = new JobEntity();

                job.setExternalJobId(externalId);
                job.setTitle(
                        result.path("title").asText());

                job.setCompany(
                        result.path("company")
                                .path("display_name")
                                .asText("Unknown"));

                job.setLocation(
                        result.path("location")
                                .path("display_name")
                                .asText("Unknown"));

                job.setDescription(
                        result.path("description").asText());

                job.setApplyUrl(applyUrl);
                job.setSource("Adzuna");

                jobRepository.save(job);

                savedCount++;
            }

        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException(
                    "Unable to parse job search response", e);
        }

        DiscoveryResult result = new DiscoveryResult();

        result.setFoundCount(foundCount);
        result.setSavedCount(savedCount);
        result.setDuplicateCount(duplicateCount);

        return result;
    }
}