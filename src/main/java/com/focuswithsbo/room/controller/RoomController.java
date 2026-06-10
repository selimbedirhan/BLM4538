package com.focuswithsbo.room.controller;

import com.focuswithsbo.common.dto.ApiResponse;
import com.focuswithsbo.room.dto.RoomDTOs;
import com.focuswithsbo.room.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<ApiResponse<RoomDTOs.RoomResponse>> createRoom(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody RoomDTOs.CreateRoomRequest request) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Oda oluşturuldu.", roomService.createRoom(userId, request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<RoomDTOs.RoomResponse>>> getPublicRooms(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success("Odalar getirildi.",
                roomService.getPublicRooms(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RoomDTOs.RoomDetailResponse>> getRoomDetail(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success("Oda detayı getirildi.", roomService.getRoomDetail(id)));
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<ApiResponse<RoomDTOs.RoomResponse>> joinRoom(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Odaya katıldınız.", roomService.joinRoom(id, userId)));
    }

    @PostMapping("/join")
    public ResponseEntity<ApiResponse<RoomDTOs.RoomResponse>> joinByInviteCode(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody RoomDTOs.JoinByInviteRequest request) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Odaya katıldınız.",
                roomService.joinByInviteCode(request.inviteCode(), userId)));
    }

    @DeleteMapping("/{id}/leave")
    public ResponseEntity<ApiResponse<Void>> leaveRoom(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        roomService.leaveRoom(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Odadan ayrıldınız.", null));
    }

    @PatchMapping("/{id}/focus-status")
    public ResponseEntity<ApiResponse<Void>> updateFocusStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @RequestParam boolean isFocusing) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        roomService.updateFocusStatus(id, userId, isFocusing);
        return ResponseEntity.ok(ApiResponse.success("Durum güncellendi.", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRoom(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {
        UUID userId = UUID.fromString(userDetails.getUsername());
        roomService.deleteRoom(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Oda silindi.", null));
    }
}
