package com.careeriq.ai.job.service;

import com.careeriq.ai.generated.model.DiscoveryResult;
import com.careeriq.ai.generated.model.JobDiscoveryRequest;
import com.careeriq.ai.job.entity.JobEntity;
import com.careeriq.ai.job.repository.JobRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobDiscoveryService {

    private final JobRepository jobRepository;

    public JobDiscoveryService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public DiscoveryResult discoverJobs(
            JobDiscoveryRequest request) {

        // Temporary sample data for local development.
        List<JobEntity> sampleJobs = List.of(
                createJob(
                        "DEMO-JAVA-001",
                        "Java Backend Developer",
                        "Example Technologies",
                        "Bengaluru",
                        "Java, Spring Boot, REST APIs, MySQL"
                ),
                createJob(
                        "DEMO-SPRING-002",
                        "Spring Boot Developer",
                        "Sample Solutions",
                        "Hyderabad",
                        "Spring Boot, Microservices, Docker"
                ),
                createJob(
                        "DEMO-BACKEND-003",
                        "Backend Software Engineer",
                        "Demo Software",
                        "Noida",
                        "Java, SQL, REST APIs, AWS"
                )
        );

        int saved = 0;
        int duplicates = 0;

        for (JobEntity job : sampleJobs) {

            if (jobRepository.existsByExternalJobId(
                    job.getExternalJobId())) {

                duplicates++;
                continue;
            }

            jobRepository.save(job);
            saved++;
        }

        DiscoveryResult result = new DiscoveryResult();

        result.setFoundCount(sampleJobs.size());
        result.setSavedCount(saved);
        result.setDuplicateCount(duplicates);

        return result;
    }

    private JobEntity createJob(
            String externalId,
            String title,
            String company,
            String location,
            String description) {

        JobEntity job = new JobEntity();

        job.setExternalJobId(externalId);
        job.setTitle(title);
        job.setCompany(company);
        job.setLocation(location);
        job.setSource("DEMO");

        // Placeholder URL for local testing only.
        job.setApplyUrl("https://example.com/jobs/" + externalId);

        job.setDescription(description);

        return job;
    }
}