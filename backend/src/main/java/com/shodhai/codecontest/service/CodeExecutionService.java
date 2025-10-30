package com.shodhai.codecontest.service;

import com.shodhai.codecontest.model.Submission;
import com.shodhai.codecontest.model.TestCase;

public interface CodeExecutionService {
    void executeAndJudge(Submission submission, TestCase testCase);
}
