package com.shodhai.codecontest.repository;

import com.shodhai.codecontest.model.Problem;
import com.shodhai.codecontest.model.Submission;
import com.shodhai.codecontest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByUser(User user);
    List<Submission> findByProblem(Problem problem);
    List<Submission> findByUserAndProblem(User user, Problem problem);
}
