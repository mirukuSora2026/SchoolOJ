package com.mirukusora26.soj.services;

import com.mirukusora26.soj.entity.Testcases;
import com.mirukusora26.soj.repo.TestcasesRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
@ConditionalOnProperty(name = "soj.export.problem-id")
public class DmojProblemExporter implements CommandLineRunner {

    private final TestcasesRepository testcases;
    private final long problemId;

    public DmojProblemExporter(
            TestcasesRepository repo,
            @Value("${soj.export.problem-id}") long problemId) {
        this.testcases = repo;
        this.problemId = problemId;
    }

    @Override
    public void run(String... args) throws IOException {
        var cases = testcases.findAllByProblemIdOrderByIdAsc(problemId);
        if (cases.isEmpty()) {
            throw new IllegalStateException("내보낼 테스트케이스가 없습니다.");
        }

        Path root = Files.createDirectories(Path.of("build", "dmoj-export"));
        Path run = Files.createTempDirectory(root, "run-");
        Path folder = Files.createDirectory(run.resolve("soj" + problemId));
        StringBuilder yaml = new StringBuilder("test_cases:\n");

        for (int i = 0; i < cases.size(); i++) {
            Testcases tc = cases.get(i);
            int number = i + 1;

            if (tc.getInput() == null || tc.getExpectedOut() == null) {
                throw new IllegalStateException("입력 또는 정답이 없는 케이스: " + tc.getId());
            }

            Files.writeString(folder.resolve(number + ".in"), tc.getInput());
            Files.writeString(folder.resolve(number + ".out"), tc.getExpectedOut());
            yaml.append("  - {in: %d.in, out: %d.out, points: 1}\n"
                    .formatted(number, number));
        }

        Files.writeString(folder.resolve("init.yml"), yaml.toString());
        System.out.println("DMOJ 문제 풀더 : " + folder.toAbsolutePath());

    }
}
