package com.shodhai.codecontest.repository;

import com.shodhai.codecontest.model.Problem;
import com.shodhai.codecontest.model.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestCaseRepository extends JpaRepository<TestCase, Long> {
    List<TestCase> findByProblem(Problem problem);
    List<TestCase> findByProblemAndIsPublic(Problem problem, Boolean isPublic);
}
