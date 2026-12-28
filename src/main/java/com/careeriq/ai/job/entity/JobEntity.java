package com.careeriq.ai.job.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Getter
@Setter
public class JobEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String externalJobId;

    @Column(nullable = false)
    private String title;

    private String company;

    private String location;

    private String source;

    @Column(length = 2048)
    private String applyUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    private LocalDateTime discoveredAt;

    @PrePersist
    public void prePersist() {
        discoveredAt = LocalDateTime.now();
    }
}