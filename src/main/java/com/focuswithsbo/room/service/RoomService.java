package com.focuswithsbo.room.service;

import com.focuswithsbo.common.exception.BadRequestException;
import com.focuswithsbo.common.exception.DuplicateResourceException;
import com.focuswithsbo.common.exception.ResourceNotFoundException;
import com.focuswithsbo.room.dto.RoomDTOs;
import com.focuswithsbo.room.entity.Room;
import com.focuswithsbo.room.entity.RoomMember;
import com.focuswithsbo.room.repository.RoomMemberRepository;
import com.focuswithsbo.room.repository.RoomRepository;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoomService {

    private static final String INVITE_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int INVITE_CODE_LENGTH = 8;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final UserRepository userRepository;

    @Transactional
    public RoomDTOs.RoomResponse createRoom(UUID userId, RoomDTOs.CreateRoomRequest request) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + userId));

        Room room = Room.builder()
                .name(request.name())
                .description(request.description())
                .owner(owner)
                .isPrivate(request.isPrivate() != null ? request.isPrivate() : false)
                .maxMembers(request.maxMembers() != null ? request.maxMembers() : 10)
                .inviteCode(Boolean.TRUE.equals(request.isPrivate()) ? generateInviteCode() : null)
                .build();

        roomRepository.save(room);

        RoomMember membership = RoomMember.builder()
                .room(room)
                .user(owner)
                .build();
        roomMemberRepository.save(membership);

        log.info("Oda oluşturuldu: roomId={}, userId={}", room.getId(), userId);
        return toRoomResponse(room, 1);
    }

    @Transactional(readOnly = true)
    public Page<RoomDTOs.RoomResponse> getPublicRooms(Pageable pageable) {
        return roomRepository.findPublicRoomsWithMemberCount(pageable);
    }

    @Transactional(readOnly = true)
    public RoomDTOs.RoomDetailResponse getRoomDetail(UUID roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Oda bulunamadı: " + roomId));
        List<RoomMember> members = roomMemberRepository.findByRoom_IdWithUser(roomId);
        return toRoomDetailResponse(room, members);
    }

    @Transactional
    public RoomDTOs.RoomResponse joinRoom(UUID roomId, UUID userId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Oda bulunamadı: " + roomId));

        if (Boolean.TRUE.equals(room.getIsPrivate())) {
            throw new BadRequestException("Bu oda gizlidir. Davet kodu ile katılın.");
        }

        return joinRoomInternal(room, userId);
    }

    @Transactional
    public RoomDTOs.RoomResponse joinByInviteCode(String inviteCode, UUID userId) {
        Room room = roomRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new ResourceNotFoundException("Geçersiz davet kodu."));
        return joinRoomInternal(room, userId);
    }

    @Transactional
    public void leaveRoom(UUID roomId, UUID userId) {
        RoomMember member = roomMemberRepository.findByRoom_IdAndUser_Id(roomId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Bu odada üyeliğiniz bulunmuyor."));
        roomMemberRepository.delete(member);
        log.info("Odadan ayrıldı: roomId={}, userId={}", roomId, userId);
    }

    @Transactional
    public void updateFocusStatus(UUID roomId, UUID userId, boolean isFocusing) {
        RoomMember member = roomMemberRepository.findByRoom_IdAndUser_Id(roomId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Bu odada üyeliğiniz bulunmuyor."));
        member.setIsFocusing(isFocusing);
        roomMemberRepository.save(member);
    }

    @Transactional
    public void deleteRoom(UUID roomId, UUID userId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Oda bulunamadı: " + roomId));
        if (!room.getOwner().getId().equals(userId)) {
            throw new BadRequestException("Odayı yalnızca sahibi silebilir.");
        }
        roomRepository.delete(room);
    }

    private RoomDTOs.RoomResponse joinRoomInternal(Room room, UUID userId) {
        boolean alreadyMember = roomMemberRepository.existsByRoom_IdAndUser_Id(room.getId(), userId);
        if (alreadyMember) {
            throw new DuplicateResourceException("Bu odaya zaten katıldınız.");
        }
        int currentCount = roomMemberRepository.countByRoom_Id(room.getId());
        if (currentCount >= room.getMaxMembers()) {
            throw new BadRequestException("Oda dolu. Maksimum üye sayısına ulaşıldı.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + userId));
        RoomMember member = RoomMember.builder()
                .room(room)
                .user(user)
                .build();
        roomMemberRepository.save(member);
        log.info("Odaya katıldı: roomId={}, userId={}", room.getId(), userId);
        return toRoomResponse(room, currentCount + 1);
    }

    private String generateInviteCode() {
        StringBuilder sb = new StringBuilder(INVITE_CODE_LENGTH);
        for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
            sb.append(INVITE_CODE_CHARS.charAt(SECURE_RANDOM.nextInt(INVITE_CODE_CHARS.length())));
        }
        return sb.toString();
    }

    private RoomDTOs.RoomResponse toRoomResponse(Room room, int memberCount) {
        return new RoomDTOs.RoomResponse(
                room.getId(), room.getName(), room.getDescription(),
                room.getOwner().getUsername(), room.getIsPrivate(),
                room.getMaxMembers(), room.getInviteCode(),
                memberCount, room.getCreatedAt()
        );
    }

    private RoomDTOs.RoomDetailResponse toRoomDetailResponse(Room room, List<RoomMember> members) {
        List<RoomDTOs.RoomMemberDTO> memberDTOs = members.stream()
                .map(m -> new RoomDTOs.RoomMemberDTO(
                        m.getUser().getId(), m.getUser().getUsername(),
                        m.getUser().getDisplayName(), m.getUser().getAvatarUrl(),
                        m.getIsFocusing(), m.getJoinedAt()
                ))
                .collect(Collectors.toList());
        return new RoomDTOs.RoomDetailResponse(
                room.getId(), room.getName(), room.getDescription(),
                room.getOwner().getUsername(), room.getIsPrivate(),
                room.getMaxMembers(), room.getInviteCode(),
                memberDTOs, room.getCreatedAt()
        );
    }
}
