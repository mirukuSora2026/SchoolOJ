package com.mirukusora26.soj.repo;

import com.mirukusora26.soj.entity.Testcases;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestcasesRepository extends JpaRepository<Testcases, Long> {
    List<Testcases> findAllByProblemIdOrderByIdAsc(long problemId);

}
