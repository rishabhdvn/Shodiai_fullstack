package com.shodhai.codecontest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionRequestDto {
    @NotNull
    private Long userId;
    
    @NotNull
    private Long problemId;
    
    @NotBlank
    private String code;
    
    @NotBlank
    private String language;
}
