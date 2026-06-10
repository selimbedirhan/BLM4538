package com.focuswithsbo.leaderboard.service;

import com.focuswithsbo.dailystats.repository.DailyStatsRepository;
import com.focuswithsbo.friendship.repository.FriendshipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeaderboardService {

    private final DailyStatsRepository dailyStatsRepository;
    private final FriendshipRepository friendshipRepository;

    public record LeaderboardEntry(
            UUID userId,
            String username,
            String displayName,
            String avatarUrl,
            long totalMinutes,
            int rank
    ) {}

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getGlobalWeekly(int limit) {
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = LocalDate.now();
        return dailyStatsRepository.findTopUsersByMinutes(weekStart, weekEnd, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getGlobalMonthly(int limit) {
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        LocalDate monthEnd = LocalDate.now();
        return dailyStatsRepository.findTopUsersByMinutes(monthStart, monthEnd, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getFriendsWeekly(UUID userId, int limit) {
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = LocalDate.now();
        return dailyStatsRepository.findTopFollowingByMinutes(userId, weekStart, weekEnd, PageRequest.of(0, limit));
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> getRoomWeekly(UUID roomId, int limit) {
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate weekEnd = LocalDate.now();
        return dailyStatsRepository.findTopRoomMembersByMinutes(roomId, weekStart, weekEnd, PageRequest.of(0, limit));
    }
}
