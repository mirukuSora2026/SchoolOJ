package com.mirukusora26.soj.dto;

import java.time.LocalDateTime;

public record SubmissionSummary(
        long id,
        long problemId,
        String status,
        LocalDateTime submittedAt
) {}