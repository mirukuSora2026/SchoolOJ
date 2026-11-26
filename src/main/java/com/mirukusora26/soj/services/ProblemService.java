package com.mirukusora26.soj.services;

import com.mirukusora26.soj.databases.DatabaseInitializer;
import com.mirukusora26.soj.dto.ProblemCreateRequest;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProblemService {

    private final DatabaseInitializer database;

    public ProblemService(DatabaseInitializer database) {
        this.database = database;
    }

    @Transactional
    public long createProblem(long userId, ProblemCreateRequest request) {
        boolean canCreate = database.queryBoolean("""
                SELECT EXISTS (
                    SELECT 1 FROM users
                    WHERE id = ? AND is_active AND role IN ('ADMIN', 'TEACHER')
                )
                """, userId);
        if (!canCreate) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "문제를 등록할 권한이 없습니다.");
        }

        long problemId;
        try {
            problemId = database.insertReturningId("""
                    INSERT INTO problems (problem_title, problem_explanation)
                    VALUES (?, ?)
                    ON CONFLICT (problem_title) DO NOTHING
                    RETURNING id
                    """, request.title(), request.explanation());
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 문제 제목입니다.", e);
        }

        for (ProblemCreateRequest.Testcase testcase : request.testcases()) {
            database.update("""
                    INSERT INTO testcases (problem_id, input, expected_out)
                    VALUES (?, ?, ?)
                    """, problemId, testcase.input(), testcase.expected());
        }
        return problemId;
    }
}
