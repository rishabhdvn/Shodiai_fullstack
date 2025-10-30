package com.shodhai.codecontest.controller;

import com.shodhai.codecontest.dto.ContestDto;
import com.shodhai.codecontest.dto.LeaderboardResponseDto;
import com.shodhai.codecontest.service.ContestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contests")
@RequiredArgsConstructor
public class ContestController {

    private final ContestService contestService;

    @GetMapping("/{contestId}")
    public ResponseEntity<ContestDto> getContestById(@PathVariable Long contestId) {
        return ResponseEntity.ok(contestService.getContestById(contestId));
    }

    @GetMapping("/{contestId}/leaderboard")
    public ResponseEntity<LeaderboardResponseDto> getLeaderboard(@PathVariable Long contestId) {
        return ResponseEntity.ok(contestService.getLeaderboard(contestId));
    }
}
