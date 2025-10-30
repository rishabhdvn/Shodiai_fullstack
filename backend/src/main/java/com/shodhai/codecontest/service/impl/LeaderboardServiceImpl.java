package com.shodhai.codecontest.service.impl;

import com.shodhai.codecontest.model.Contest;
import com.shodhai.codecontest.model.LeaderboardEntry;
import com.shodhai.codecontest.model.Submission;
import com.shodhai.codecontest.model.User;
import com.shodhai.codecontest.repository.ContestRepository;
import com.shodhai.codecontest.repository.LeaderboardEntryRepository;
import com.shodhai.codecontest.repository.SubmissionRepository;
import com.shodhai.codecontest.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final LeaderboardEntryRepository leaderboardEntryRepository;
    private final ContestRepository contestRepository;
    private final SubmissionRepository submissionRepository;

    @Override
    @Transactional
    public void updateLeaderboard(Submission submission) {
        // Only update leaderboard if submission is accepted
        if (submission.getStatus() != Submission.SubmissionStatus.ACCEPTED) {
            return;
        }
        
        User user = submission.getUser();
        Contest contest = submission.getProblem().getContest();
        
        Optional<LeaderboardEntry> existingEntry = leaderboardEntryRepository.findByContestAndUser(contest, user);
        
        int problemsSolved = (int) submissionRepository.findByUserAndProblem(user, submission.getProblem()).stream()
                .filter(s -> s.getStatus() == Submission.SubmissionStatus.ACCEPTED)
                .count();
        
        if (problemsSolved > 0) {
            // User already solved this problem, don't update score
            return;
        }
        
        if (existingEntry.isPresent()) {
            LeaderboardEntry entry = existingEntry.get();
            entry.setScore(entry.getScore() + submission.getProblem().getPoints());
            entry.setProblemsSolved(entry.getProblemsSolved() + 1);
            entry.setLastSubmissionTime(submission.getSubmittedAt());
            leaderboardEntryRepository.save(entry);
        } else {
            LeaderboardEntry entry = LeaderboardEntry.builder()
                    .user(user)
                    .contest(contest)
                    .score(submission.getProblem().getPoints())
                    .rank(0) // Will be updated in recalculateLeaderboard
                    .problemsSolved(1)
                    .lastSubmissionTime(submission.getSubmittedAt())
                    .build();
            leaderboardEntryRepository.save(entry);
        }
        
        recalculateLeaderboard(contest.getId());
    }

    @Override
    @Transactional
    public void recalculateLeaderboard(Long contestId) {
        Contest contest = contestRepository.findById(contestId)
                .orElseThrow(() -> new RuntimeException("Contest not found with id: " + contestId));
        
        List<LeaderboardEntry> entries = leaderboardEntryRepository.findByContestOrderByRankAsc(contest);
        
        // Sort by score (desc) and then by submission time (asc)
        List<LeaderboardEntry> sortedEntries = entries.stream()
                .sorted(Comparator.comparing(LeaderboardEntry::getScore).reversed()
                        .thenComparing(LeaderboardEntry::getLastSubmissionTime))
                .collect(Collectors.toList());
        
        // Update ranks
        for (int i = 0; i < sortedEntries.size(); i++) {
            sortedEntries.get(i).setRank(i + 1);
        }
        
        leaderboardEntryRepository.saveAll(sortedEntries);
    }
}
