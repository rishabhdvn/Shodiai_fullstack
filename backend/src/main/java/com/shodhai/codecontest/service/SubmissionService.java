package com.shodhai.codecontest.service;

import com.shodhai.codecontest.dto.SubmissionRequestDto;
import com.shodhai.codecontest.dto.SubmissionResponseDto;

public interface SubmissionService {
    SubmissionResponseDto submitSolution(SubmissionRequestDto submissionRequest);
    SubmissionResponseDto getSubmissionStatus(Long submissionId);
}
