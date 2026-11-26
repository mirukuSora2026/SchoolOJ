package com.mirukusora26.soj.apis;

import com.mirukusora26.soj.dto.ProblemCreateRequest;
import com.mirukusora26.soj.entity.Problems;
import com.mirukusora26.soj.repo.ProblemsRepository;
import com.mirukusora26.soj.security.SojPrincipal;
import com.mirukusora26.soj.services.ProblemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemsRepository problems;
    private final ProblemService problemService;

    public ProblemController(ProblemsRepository problems, ProblemService problemService) {
        this.problems = problems;
        this.problemService = problemService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Problems> getProblem(@PathVariable("id") long id) {
        return ResponseEntity.of(problems.findById(id));
    }

    @PostMapping({"", "/"})
    @ResponseStatus(HttpStatus.CREATED)
    public CreatedProblem addProblem(@AuthenticationPrincipal SojPrincipal principal,
                                     @RequestBody ProblemCreateRequest request) {
        return new CreatedProblem(problemService.createProblem(principal.getUserId(), request));
    }

    public record CreatedProblem(long id) {}
}
