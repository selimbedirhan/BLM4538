package com.focuswithsbo.friendship.service;

import com.focuswithsbo.common.exception.BadRequestException;
import com.focuswithsbo.common.exception.DuplicateResourceException;
import com.focuswithsbo.common.exception.ResourceNotFoundException;
import com.focuswithsbo.friendship.entity.Friendship;
import com.focuswithsbo.friendship.repository.FriendshipRepository;
import com.focuswithsbo.user.dto.UserResponse;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    @Transactional
    public void follow(UUID followerId, UUID followingId) {
        if (followerId.equals(followingId)) {
            throw new BadRequestException("Kendinizi takip edemezsiniz.");
        }
        if (friendshipRepository.existsByFollower_IdAndFollowing_Id(followerId, followingId)) {
            throw new DuplicateResourceException("Bu kullanıcıyı zaten takip ediyorsunuz.");
        }
        User follower = userRepository.findById(followerId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + followerId));
        User following = userRepository.findById(followingId)
                .orElseThrow(() -> new ResourceNotFoundException("Takip edilecek kullanıcı bulunamadı: " + followingId));
        Friendship friendship = Friendship.builder()
                .follower(follower)
                .following(following)
                .build();
        friendshipRepository.save(friendship);
        log.info("Takip edildi: followerId={}, followingId={}", followerId, followingId);
    }

    @Transactional
    public void unfollow(UUID followerId, UUID followingId) {
        Friendship friendship = friendshipRepository
                .findByFollower_IdAndFollowing_Id(followerId, followingId)
                .orElseThrow(() -> new ResourceNotFoundException("Bu kullanıcıyı takip etmiyorsunuz."));
        friendshipRepository.delete(friendship);
        log.info("Takip bırakıldı: followerId={}, followingId={}", followerId, followingId);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getFollowing(UUID userId, Pageable pageable) {
        return friendshipRepository.findFollowingByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getFollowers(UUID userId, Pageable pageable) {
        return friendshipRepository.findFollowersByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public boolean isFollowing(UUID followerId, UUID followingId) {
        return friendshipRepository.existsByFollower_IdAndFollowing_Id(followerId, followingId);
    }

    @Transactional(readOnly = true)
    public long getFollowingCount(UUID userId) {
        return friendshipRepository.countByFollower_Id(userId);
    }

    @Transactional(readOnly = true)
    public long getFollowerCount(UUID userId) {
        return friendshipRepository.countByFollowing_Id(userId);
    }
}
