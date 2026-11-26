package com.mirukusora26.soj.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "testcases")
@Getter
@Setter
public class Testcases {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private long problemId;

    @Column(columnDefinition = "text")
    private String input;

    @Column(columnDefinition = "text")
    private String expectedOut;

    @Column(length = 20)
    @Enumerated(EnumType.STRING)
    private TestcaseStatus status;

    private boolean is_correct;
}

enum TestcaseStatus {
    CORRECT,
    COMPILE_ERROR,
    RUNTIME_ERROR,
    INVALID_INPUT,
    API_ERROR,
    NETWORK_ERROR,
    SERVER_ERROR,
    INCORRECT_RESULT,
}
