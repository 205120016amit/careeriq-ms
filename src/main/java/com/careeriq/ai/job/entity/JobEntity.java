package com.careeriq.ai.job.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "jobs",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_jobs_external_id",
                columnNames = "external_job_id"
        )
)
public class JobEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_job_id", nullable = false)
    private String externalJobId;

    @Column(nullable = false)
    private String title;

    private String company;
    private String location;
    private String source;

    @Column(length = 2048, nullable = false)
    private String applyUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime discoveredAt;

    @PrePersist
    public void prePersist() {
        if (discoveredAt == null) {
            discoveredAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }

    public String getExternalJobId() { return externalJobId; }
    public void setExternalJobId(String value) { externalJobId = value; }

    public String getTitle() { return title; }
    public void setTitle(String value) { title = value; }

    public String getCompany() { return company; }
    public void setCompany(String value) { company = value; }

    public String getLocation() { return location; }
    public void setLocation(String value) { location = value; }

    public String getSource() { return source; }
    public void setSource(String value) { source = value; }

    public String getApplyUrl() { return applyUrl; }
    public void setApplyUrl(String value) { applyUrl = value; }

    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }

    public LocalDateTime getDiscoveredAt() { return discoveredAt; }
}