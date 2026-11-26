package com.mirukusora26.soj.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
@Getter
@Setter
public class Submissions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private long submitter;

    @Column(nullable = false)
    private long problemId;

    @Column(length = 16)
    private String language;

    @Column(nullable = false, columnDefinition = "text")
    private String sourceCode;

    private boolean isCorrect;

    private LocalDateTime submittedAt;

    @Column(length = 12)
    private String status;

    @Column(columnDefinition = "text")
    private String cause;
}
