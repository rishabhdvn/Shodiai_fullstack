package com.shodhai.codecontest.service;

import com.shodhai.codecontest.dto.ContestDto;
import com.shodhai.codecontest.dto.LeaderboardResponseDto;

public interface ContestService {
    ContestDto getContestById(Long id);
    LeaderboardResponseDto getLeaderboard(Long contestId);
}
