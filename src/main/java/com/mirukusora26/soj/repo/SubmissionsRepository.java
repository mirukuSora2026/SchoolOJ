package com.mirukusora26.soj.repo;

import com.mirukusora26.soj.dto.SubmissionSummary;
import com.mirukusora26.soj.entity.Submissions;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface SubmissionsRepository
        extends JpaRepository<Submissions, Long>,
        JpaSpecificationExecutor<Submissions> {
    Optional<SubmissionSummary> findByIdAndSubmitter(long id, long submitter);

    List<SubmissionSummary> findBySubmitter(long submitter, Pageable pageable);

    List<SubmissionSummary> findBySubmitterAndStatus(
            long submitter, String status, Pageable pageable);
}