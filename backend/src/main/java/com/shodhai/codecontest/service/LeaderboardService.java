package com.shodhai.codecontest.service;

import com.shodhai.codecontest.model.Submission;

public interface LeaderboardService {
    void updateLeaderboard(Submission submission);
    void recalculateLeaderboard(Long contestId);
}
