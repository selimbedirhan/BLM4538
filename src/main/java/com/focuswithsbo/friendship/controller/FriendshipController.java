package com.focuswithsbo.friendship.controller;

import com.focuswithsbo.common.dto.ApiResponse;
import com.focuswithsbo.friendship.service.FriendshipService;
import com.focuswithsbo.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/{targetId}/follow")
    public ResponseEntity<ApiResponse<Void>> follow(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID targetId) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        friendshipService.follow(userId, targetId);
        return ResponseEntity.ok(ApiResponse.success("Takip edildi.", null));
    }

    @DeleteMapping("/{targetId}/follow")
    public ResponseEntity<ApiResponse<Void>> unfollow(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID targetId) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        friendshipService.unfollow(userId, targetId);
        return ResponseEntity.ok(ApiResponse.success("Takip bırakıldı.", null));
    }

    @GetMapping("/{userId}/following")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getFollowing(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("Takip edilenler getirildi.",
                friendshipService.getFollowing(userId, PageRequest.of(page, size))));
    }

    @GetMapping("/{userId}/followers")
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getFollowers(
            @PathVariable UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("Takipçiler getirildi.",
                friendshipService.getFollowers(userId, PageRequest.of(page, size))));
    }

    @GetMapping("/{targetId}/is-following")
    public ResponseEntity<ApiResponse<Boolean>> isFollowing(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID targetId) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Takip durumu kontrol edildi.",
                friendshipService.isFollowing(userId, targetId)));
    }
}
