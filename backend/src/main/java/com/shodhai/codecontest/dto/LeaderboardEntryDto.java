package com.shodhai.codecontest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaderboardEntryDto {
    private Long id;
    private String username;
    private Integer rank;
    private Integer score;
    private Integer problemsSolved;
}
