package com.mirukusora26.soj.dto;

import java.time.LocalDateTime;

public record SubmissionSummary(
        long id,
        long problemId,
        String language,
        String status,
        LocalDateTime submittedAt
) {}
