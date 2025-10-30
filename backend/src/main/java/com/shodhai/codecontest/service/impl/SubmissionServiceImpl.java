package com.shodhai.codecontest.service.impl;

import com.shodhai.codecontest.dto.SubmissionRequestDto;
import com.shodhai.codecontest.dto.SubmissionResponseDto;
import com.shodhai.codecontest.model.Problem;
import com.shodhai.codecontest.model.Submission;
import com.shodhai.codecontest.model.TestCase;
import com.shodhai.codecontest.model.User;
import com.shodhai.codecontest.repository.ProblemRepository;
import com.shodhai.codecontest.repository.SubmissionRepository;
import com.shodhai.codecontest.repository.TestCaseRepository;
import com.shodhai.codecontest.repository.UserRepository;
import com.shodhai.codecontest.service.CodeExecutionService;
import com.shodhai.codecontest.service.LeaderboardService;
import com.shodhai.codecontest.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final ProblemRepository problemRepository;
    private final TestCaseRepository testCaseRepository;
    private final CodeExecutionService codeExecutionService;
    private final LeaderboardService leaderboardService;

    @Override
    @Transactional
    public SubmissionResponseDto submitSolution(SubmissionRequestDto submissionRequest) {
        User user = userRepository.findById(submissionRequest.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        
        Problem problem = problemRepository.findById(submissionRequest.getProblemId())
                .orElseThrow(() -> new EntityNotFoundException("Problem not found"));
        
        Submission submission = Submission.builder()
                .user(user)
                .problem(problem)
                .code(submissionRequest.getCode())
                .language(submissionRequest.getLanguage())
                .status(Submission.SubmissionStatus.PENDING)
                .submittedAt(LocalDateTime.now())
                .build();
        
        submission = submissionRepository.save(submission);
        
        // Start asynchronous processing
        processSubmissionAsync(submission.getId());
        
        return mapToSubmissionResponseDto(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionResponseDto getSubmissionStatus(Long submissionId) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId));
        
        return mapToSubmissionResponseDto(submission);
    }
    
    @Async
    @Transactional
    public void processSubmissionAsync(Long submissionId) {
        try {
            Submission submission = submissionRepository.findById(submissionId)
                    .orElseThrow(() -> new EntityNotFoundException("Submission not found with id: " + submissionId));
            
            submission.setStatus(Submission.SubmissionStatus.RUNNING);
            submissionRepository.save(submission);
            
            List<TestCase> testCases = testCaseRepository.findByProblem(submission.getProblem());
            
            if (testCases.isEmpty()) {
                submission.setStatus(Submission.SubmissionStatus.RUNTIME_ERROR);
                submission.setOutput("No test cases found for the problem");
                submission.setJudgedAt(LocalDateTime.now());
                submissionRepository.save(submission);
                return;
            }
            
            boolean allPassed = true;
            
            for (TestCase testCase : testCases) {
                // Create a clone of submission for this test case
                Submission testSubmission = Submission.builder()
                        .code(submission.getCode())
                        .language(submission.getLanguage())
                        .build();
                
                codeExecutionService.executeAndJudge(testSubmission, testCase);
                
                if (testSubmission.getStatus() != Submission.SubmissionStatus.ACCEPTED) {
                    submission.setStatus(testSubmission.getStatus());
                    submission.setOutput(testSubmission.getOutput());
                    submission.setExecutionTime(testSubmission.getExecutionTime());
                    submission.setMemoryUsed(testSubmission.getMemoryUsed());
                    allPassed = false;
                    break;
                }
            }
            
            if (allPassed) {
                submission.setStatus(Submission.SubmissionStatus.ACCEPTED);
                submission.setOutput("All test cases passed!");
                
                // Update leaderboard
                leaderboardService.updateLeaderboard(submission);
            }
            
            submission.setJudgedAt(LocalDateTime.now());
            submissionRepository.save(submission);
            
        } catch (Exception e) {
            log.error("Error processing submission: {}", e.getMessage());
            Submission submission = submissionRepository.findById(submissionId).orElse(null);
            if (submission != null) {
                submission.setStatus(Submission.SubmissionStatus.RUNTIME_ERROR);
                submission.setOutput("Internal error: " + e.getMessage());
                submission.setJudgedAt(LocalDateTime.now());
                submissionRepository.save(submission);
            }
        }
    }
    
    private SubmissionResponseDto mapToSubmissionResponseDto(Submission submission) {
        return SubmissionResponseDto.builder()
                .id(submission.getId())
                .status(submission.getStatus().toString())
                .output(submission.getOutput())
                .executionTime(submission.getExecutionTime())
                .memoryUsed(submission.getMemoryUsed())
                .submittedAt(submission.getSubmittedAt())
                .judgedAt(submission.getJudgedAt())
                .build();
    }
}
