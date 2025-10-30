package com.shodhai.codecontest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionResponseDto {
    private Long id;
    private String status;
    private String output;
    private Integer executionTime;
    private Integer memoryUsed;
    private LocalDateTime submittedAt;
    private LocalDateTime judgedAt;
}
