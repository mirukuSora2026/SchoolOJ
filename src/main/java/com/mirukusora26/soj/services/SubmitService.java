package com.mirukusora26.soj.services;

import com.mirukusora26.soj.databases.DatabaseInitializer;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubmitService {

    private final DatabaseInitializer database;

    public SubmitService(DatabaseInitializer database) { this.database = database; }

    @Transactional
    public long createSubmit(long userId, long problemId, String sourceCode) {
        boolean canSubmit = database.queryBoolean("""
                SELECT EXISTS (
                    SELECT 1 FROM users
                    WHERE id = ? AND is_active
                )
                """, userId);
        if (!canSubmit) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "문제를 제출할 권한이 없습니다.");
        }

        /*
        {
            "problemId": <Long>,
            "sourceCode": <String(Text)>
        }
         */

        if (problemId <= 0 || sourceCode == null || sourceCode.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "문제 번호와 소스 코드가 필요합니다.");
        }

        try {
            return database.insertReturningId("""
                    INSERT INTO submissions (submitter, problem_id, source_code, status) 
                    SELECT ?, p.id, ?, 'PENDING'
                    FROM problems p
                    WHERE p.id = ? AND p.is_active
                    RETURNING id
                    """, userId, sourceCode, problemId);
        } catch (EmptyResultDataAccessException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "제출할 수 있는 문제가 없습니다.");
        }
    }
}
