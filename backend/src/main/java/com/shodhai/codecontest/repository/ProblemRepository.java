package com.shodhai.codecontest.repository;

import com.shodhai.codecontest.model.Contest;
import com.shodhai.codecontest.model.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProblemRepository extends JpaRepository<Problem, Long> {
    List<Problem> findByContest(Contest contest);
    List<Problem> findByContestId(Long contestId);
}
