package com.shodhai.codecontest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProblemDetailDto {
    private Long id;
    private String title;
    private String description;
    private Integer points;
    private Integer timeLimit;
    private Integer memoryLimit;
    private List<TestCaseDto> publicTestCases;
}
