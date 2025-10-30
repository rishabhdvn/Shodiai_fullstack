package com.shodhai.codecontest.controller;

import com.shodhai.codecontest.dto.SubmissionRequestDto;
import com.shodhai.codecontest.dto.SubmissionResponseDto;
import com.shodhai.codecontest.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    public ResponseEntity<SubmissionResponseDto> submitSolution(@Valid @RequestBody SubmissionRequestDto submissionRequest) {
        return ResponseEntity.ok(submissionService.submitSolution(submissionRequest));
    }

    @GetMapping("/{submissionId}")
    public ResponseEntity<SubmissionResponseDto> getSubmissionStatus(@PathVariable Long submissionId) {
        return ResponseEntity.ok(submissionService.getSubmissionStatus(submissionId));
    }
}
