package com.focuswithsbo.room.dto;
 
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
 
import java.time.Instant;
import java.util.List;
import java.util.UUID;
 
public final class RoomDTOs {
 
    private RoomDTOs() {}
 
    public record CreateRoomRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String description,
            Boolean isPrivate,
            @Min(2) @Max(50) Integer maxMembers
    ) {}
 
    public record RoomResponse(
            UUID id,
            String name,
            String description,
            String ownerUsername,
            Boolean isPrivate,
            Integer maxMembers,
            String inviteCode,
            Integer currentMemberCount,
            Instant createdAt
    ) {}
 
    public record RoomDetailResponse(
            UUID id,
            String name,
            String description,
            String ownerUsername,
            Boolean isPrivate,
            Integer maxMembers,
            String inviteCode,
            List<RoomMemberDTO> members,
            Instant createdAt
    ) {}
 
    public record RoomMemberDTO(
            UUID userId,
            String username,
            String displayName,
            String avatarUrl,
            Boolean isFocusing,
            Instant joinedAt
    ) {}
 
    public record JoinByInviteRequest(
            @NotBlank String inviteCode
    ) {}
}
