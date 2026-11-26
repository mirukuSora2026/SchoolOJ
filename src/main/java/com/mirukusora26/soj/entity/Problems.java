package com.mirukusora26.soj.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "problems")
@Getter
@Setter
public class Problems {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(length = 50, nullable = false, unique = true)
    private String problemTitle;

    @Column(nullable = false, columnDefinition = "text")
    private String problemExplanation;

    private int problemSolvedCount;

    private int problemSubmissionCount;

    private boolean isActive;

    private LocalDateTime createdAt;
}
