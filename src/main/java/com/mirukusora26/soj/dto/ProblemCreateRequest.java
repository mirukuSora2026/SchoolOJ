package com.mirukusora26.soj.dto;

import java.util.List;
import java.util.Objects;

public record ProblemCreateRequest(String title, String explanation, List<Testcase> testcases) {

    public ProblemCreateRequest {
        if (title == null || title.isBlank() || title.codePointCount(0, title.length()) > 50) {
            throw new IllegalArgumentException("제목은 1자 이상 50자 이하여야 합니다.");
        }
        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException("문제 설명을 입력하세요.");
        }
        if (testcases == null || testcases.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("테스트케이스 배열을 입력하세요.");
        }
    }

    public record Testcase(String input, String expected) {
        public Testcase {
            if (input == null || expected == null) {
                throw new IllegalArgumentException("각 테스트케이스에 input과 expected가 필요합니다.");
            }
        }
    }
}
