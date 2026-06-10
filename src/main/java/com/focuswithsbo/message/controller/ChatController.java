package com.focuswithsbo.message.controller;

import com.focuswithsbo.message.dto.ChatDTOs;
import com.focuswithsbo.message.entity.Message;
import com.focuswithsbo.message.repository.MessageRepository;
import com.focuswithsbo.room.entity.Room;
import com.focuswithsbo.room.entity.RoomMember;
import com.focuswithsbo.room.repository.RoomMemberRepository;
import com.focuswithsbo.room.repository.RoomRepository;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final MessageRepository messageRepository;
    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final UserRepository userRepository;

    @MessageMapping("/rooms/{roomId}/send")
    public void sendMessage(
            @DestinationVariable String roomId,
            @Payload ChatDTOs.SendMessageRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        UUID parsedRoomId = UUID.fromString(roomId);
        String email = userDetails.getUsername();

        User sender = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        boolean isMember = roomMemberRepository.existsByRoom_IdAndUser_Id(parsedRoomId, sender.getId());
        if (!isMember) {
            log.warn("Odaya üye olmayan kullanıcı mesaj göndermeye çalıştı: userId={}, roomId={}", sender.getId(), roomId);
            return;
        }

        Room room = roomRepository.findById(parsedRoomId)
                .orElseThrow(() -> new RuntimeException("Oda bulunamadı"));

        if (request.content() == null || request.content().isBlank() || request.content().length() > 1000) {
            return;
        }

        Message message = Message.builder()
                .room(room)
                .sender(sender)
                .content(request.content().trim())
                .build();
        messageRepository.save(message);

        ChatDTOs.ChatMessageResponse response = new ChatDTOs.ChatMessageResponse(
                message.getId(), parsedRoomId, sender.getId(),
                sender.getUsername(), sender.getDisplayName(),
                sender.getAvatarUrl(), message.getContent(), message.getSentAt()
        );

        messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/messages", response);
    }

    @MessageMapping("/rooms/{roomId}/focus")
    public void broadcastFocusStatus(
            @DestinationVariable String roomId,
            @Payload ChatDTOs.FocusStatusUpdate update,
            @AuthenticationPrincipal UserDetails userDetails) {

        UUID parsedRoomId = UUID.fromString(roomId);
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        RoomMember member = roomMemberRepository.findByRoom_IdAndUser_Id(parsedRoomId, user.getId())
                .orElse(null);
        if (member == null) return;

        member.setIsFocusing(update.isFocusing());
        roomMemberRepository.save(member);

        ChatDTOs.FocusStatusUpdate broadcast = new ChatDTOs.FocusStatusUpdate(
                parsedRoomId, user.getId(), user.getUsername(), update.isFocusing()
        );
        messagingTemplate.convertAndSend("/topic/rooms/" + roomId + "/focus", broadcast);
    }

    @GetMapping("/api/rooms/{roomId}/messages")
    @ResponseBody
    public List<ChatDTOs.ChatMessageResponse> getRecentMessages(
            @PathVariable UUID roomId,
            @RequestParam(defaultValue = "50") int size) {

        return messageRepository.findByRoom_IdOrderBySentAtDesc(roomId, PageRequest.of(0, size))
                .stream()
                .map(m -> new ChatDTOs.ChatMessageResponse(
                        m.getId(), roomId, m.getSender().getId(),
                        m.getSender().getUsername(), m.getSender().getDisplayName(),
                        m.getSender().getAvatarUrl(), m.getContent(), m.getSentAt()
                ))
                .collect(Collectors.toList());
    }
}
