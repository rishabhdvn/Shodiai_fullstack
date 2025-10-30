package com.shodhai.codecontest.service.impl;

import com.shodhai.codecontest.dto.ContestDto;
import com.shodhai.codecontest.dto.LeaderboardEntryDto;
import com.shodhai.codecontest.dto.LeaderboardResponseDto;
import com.shodhai.codecontest.dto.ProblemSummaryDto;
import com.shodhai.codecontest.model.Contest;
import com.shodhai.codecontest.model.LeaderboardEntry;
import com.shodhai.codecontest.repository.ContestRepository;
import com.shodhai.codecontest.repository.LeaderboardEntryRepository;
import com.shodhai.codecontest.service.ContestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContestServiceImpl implements ContestService {

    private final ContestRepository contestRepository;
    private final LeaderboardEntryRepository leaderboardEntryRepository;

    @Override
    public ContestDto getContestById(Long id) {
        Contest contest = contestRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Contest not found with id: " + id));
        
        return mapToContestDto(contest);
    }

    @Override
    public LeaderboardResponseDto getLeaderboard(Long contestId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new EntityNotFoundException("Contest not found with id: " + contestId));
        
        List<LeaderboardEntry> entries = leaderboardEntryRepository.findByContestOrderByRankAsc(contest);
        
        return LeaderboardResponseDto.builder()
                .contestId(contest.getId())
                .contestTitle(contest.getTitle())
                .entries(entries.stream().map(this::mapToLeaderboardEntryDto).collect(Collectors.toList()))
                .build();
    }
    
    private ContestDto mapToContestDto(Contest contest) {
        List<ProblemSummaryDto> problemSummaries = contest.getProblems().stream()
                .map(problem -> ProblemSummaryDto.builder()
                        .id(problem.getId())
                        .title(problem.getTitle())
                        .points(problem.getPoints())
                        .build())
                .collect(Collectors.toList());
        
        return ContestDto.builder()
                .id(contest.getId())
                .title(contest.getTitle())
                .description(contest.getDescription())
                .startTime(contest.getStartTime())
                .endTime(contest.getEndTime())
                .problems(problemSummaries)
                .build();
    }
    
    private LeaderboardEntryDto mapToLeaderboardEntryDto(LeaderboardEntry entry) {
        return LeaderboardEntryDto.builder()
                .id(entry.getId())
                .username(entry.getUser().getUsername())
                .rank(entry.getRank())
                .score(entry.getScore())
                .problemsSolved(entry.getProblemsSolved())
                .build();
    }
}
