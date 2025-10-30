package com.shodhai.codecontest.repository;

import com.shodhai.codecontest.model.Contest;
import com.shodhai.codecontest.model.LeaderboardEntry;
import com.shodhai.codecontest.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LeaderboardEntryRepository extends JpaRepository<LeaderboardEntry, Long> {
    List<LeaderboardEntry> findByContestOrderByRankAsc(Contest contest);
    List<LeaderboardEntry> findByContestIdOrderByRankAsc(Long contestId);
    Optional<LeaderboardEntry> findByContestAndUser(Contest contest, User user);
}
