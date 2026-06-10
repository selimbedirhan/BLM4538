package com.focuswithsbo.friendship.repository;

import com.focuswithsbo.friendship.entity.Friendship;
import com.focuswithsbo.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, UUID> {

    Optional<Friendship> findByFollower_IdAndFollowing_Id(UUID followerId, UUID followingId);

    boolean existsByFollower_IdAndFollowing_Id(UUID followerId, UUID followingId);

    long countByFollower_Id(UUID followerId);

    long countByFollowing_Id(UUID followingId);

    @Query("""
            SELECT new com.focuswithsbo.user.dto.UserResponse(
                u.id, u.email, u.username, u.displayName, u.avatarUrl,
                u.totalFocusMinutes, u.currentStreak, u.longestStreak,
                u.dailyGoalMinutes, u.createdAt
            )
            FROM Friendship f JOIN f.following u
            WHERE f.follower.id = :userId
            """)
    Page<UserResponse> findFollowingByUserId(UUID userId, Pageable pageable);

    @Query("""
            SELECT new com.focuswithsbo.user.dto.UserResponse(
                u.id, u.email, u.username, u.displayName, u.avatarUrl,
                u.totalFocusMinutes, u.currentStreak, u.longestStreak,
                u.dailyGoalMinutes, u.createdAt
            )
            FROM Friendship f JOIN f.follower u
            WHERE f.following.id = :userId
            """)
    Page<UserResponse> findFollowersByUserId(UUID userId, Pageable pageable);
}
