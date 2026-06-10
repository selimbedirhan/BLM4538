package com.focuswithsbo.message.dto;

import java.time.Instant;
import java.util.UUID;

public final class ChatDTOs {

    private ChatDTOs() {}

    public record SendMessageRequest(
            String content
    ) {}

    public record ChatMessageResponse(
            UUID id,
            UUID roomId,
            UUID senderId,
            String senderUsername,
            String senderDisplayName,
            String senderAvatarUrl,
            String content,
            Instant sentAt
    ) {}

    public record FocusStatusUpdate(
            UUID roomId,
            UUID userId,
            String username,
            boolean isFocusing
    ) {}

    public record RoomPresenceUpdate(
            UUID roomId,
            UUID userId,
            String username,
            String type
    ) {}
}
