package com.mirukusora26.soj.services;

import com.mirukusora26.soj.databases.DatabaseInitializer;
import com.mirukusora26.soj.dto.SubmitRequest;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SubmitService {

    private static final List<String> EXECUTOR_IDS = List.of("CPP17", "PY3");
    private final DatabaseInitializer database;

    public SubmitService(DatabaseInitializer database) { this.database = database; }

    @Transactional
    public long createSubmit(long userId, SubmitRequest request) {
        boolean canSubmit = database.queryBoolean("""
                SELECT EXISTS (
                    SELECT 1 FROM users
                    WHERE id = ? AND is_active
                )
                """, userId);
        if (!canSubmit) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "문제를 제출할 권한이 없습니다.");
        }

        if (request.problemId() <= 0 || request.sourceCode() == null || request.sourceCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "문제 번호와 소스 코드가 필요합니다.");
        }
        if (request.language() == null || !EXECUTOR_IDS.contains(request.language())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "지원하는 채점 언어를 지정하세요: " + String.join(", ", EXECUTOR_IDS));
        }

        try {
            return database.insertReturningId("""
                    INSERT INTO submissions (submitter, problem_id, language, source_code, status)
                    SELECT ?, p.id, ?, ?, 'PENDING'
                    FROM problems p
                    WHERE p.id = ? AND p.is_active
                    RETURNING id
                    """, userId, request.language(), request.sourceCode(), request.problemId());
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "제출할 수 있는 문제가 없습니다.");
        }
    }
}
