package com.mirukusora26.soj.apis;

import com.mirukusora26.soj.dto.SubmissionSummary;
import com.mirukusora26.soj.dto.SubmitRequest;
import com.mirukusora26.soj.dto.SubmitResponse;
import com.mirukusora26.soj.entity.Submissions;
import com.mirukusora26.soj.repo.SubmissionsRepository;
import com.mirukusora26.soj.security.SojPrincipal;
import com.mirukusora26.soj.services.SubmitService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import org.springframework.data.jpa.domain.PredicateSpecification;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionsController {

    private final SubmitService submitService;
    private final SubmissionsRepository submissionsRepository;

    public SubmissionsController(SubmitService submitService,
                                 SubmissionsRepository repo) {
        this.submitService = submitService;
        this.submissionsRepository = repo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubmitResponse submit(@AuthenticationPrincipal SojPrincipal principal,
                                 @RequestBody SubmitRequest req)
    {
        long id = submitService.createSubmit(
                principal.getUserId(), req.problemId(), req.sourceCode());
        return new SubmitResponse(id);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubmissionSummary> getSubmit(
            @AuthenticationPrincipal SojPrincipal principal,
            @PathVariable("id") long id) {
        return ResponseEntity.of(
                submissionsRepository.findByIdAndSubmitter(id, principal.getUserId())
        );
    }

    @GetMapping("/list/{page}")
    public ResponseEntity<List<SubmissionSummary>> listSubmissions(
            @AuthenticationPrincipal SojPrincipal principal,
            @PathVariable("page") int page,
            @RequestParam(name = "status", required = false) String status,
            @RequestParam(name = "id", required = false) Long id,
            @RequestParam(name = "problem", required = false) Long problemId,
            @RequestParam(name = "is_desc", defaultValue = "true") boolean isDesc) {

        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "페이지는 0부터 시작합니다.");
        }

        long userId = principal.getUserId();
        PredicateSpecification<Submissions> filter =
                (row, cb) -> cb.equal(row.get("submitter"), userId);

        if (id != null) {
            filter = filter.and((row, cb) -> cb.equal(row.get("id"), id));
        }
        if (problemId != null) {
            filter = filter.and((row, cb) -> cb.equal(row.get("problemId"), problemId));
        }
        if (status != null && !status.isBlank()) {
            filter = filter.and((row, cb) -> cb.equal(row.get("status"), status.strip()));
        }

        Sort.Direction direction = isDesc ? Sort.Direction.DESC : Sort.Direction.ASC;
        var pageable = PageRequest.of(page, 25, Sort.by(direction, "id"));

        List<SubmissionSummary> submissions = submissionsRepository.findBy(
                filter,
                query -> query.as(SubmissionSummary.class).slice(pageable).getContent()
        );
        return ResponseEntity.ok(submissions);
    }
}
