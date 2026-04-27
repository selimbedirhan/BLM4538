package com.focuswithsbo.focussession.controller;

import com.focuswithsbo.common.dto.ApiResponse;
import com.focuswithsbo.focussession.dto.FocusSessionResponse;
import com.focuswithsbo.focussession.dto.StartSessionRequest;
import com.focuswithsbo.focussession.service.FocusSessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * FocusSessionController — Timer REST API Endpoint'leri
 *
 * Tüm endpoint'ler JWT koruması altındadır; kullanıcı kimliği
 * Spring Security'nin @AuthenticationPrincipal anotasyonuyla alınır.
 *
 * Endpoint'ler:
 * POST   /api/sessions/start            → Yeni oturum başlat
 * POST   /api/sessions/{id}/pause       → Oturumu duraklat
 * POST   /api/sessions/{id}/resume      → Oturumu devam ettir
 * POST   /api/sessions/{id}/finish      → Oturumu tamamla
 * POST   /api/sessions/{id}/cancel      → Oturumu iptal et
 * GET    /api/sessions/history          → Geçmiş oturumları listele (sayfalı)
 */
@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class FocusSessionController {

    private final FocusSessionService sessionService;

    /**
     * POST /api/sessions/start
     * Yeni bir odaklanma oturumu başlatır.
     */
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<FocusSessionResponse>> start(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody StartSessionRequest request) {

        UUID userId = UUID.fromString(userDetails.getUsername());
        FocusSessionResponse response = sessionService.start(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Oturum başlatıldı.", response));
    }

    /**
     * POST /api/sessions/{id}/pause
     * Çalışan oturumu duraklatır.
     */
    @PostMapping("/{id}/pause")
    public ResponseEntity<ApiResponse<FocusSessionResponse>> pause(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {

        UUID userId = UUID.fromString(userDetails.getUsername());
        FocusSessionResponse response = sessionService.pause(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Oturum duraklatıldı.", response));
    }

    /**
     * POST /api/sessions/{id}/resume
     * Duraklatılmış oturumu devam ettirir.
     */
    @PostMapping("/{id}/resume")
    public ResponseEntity<ApiResponse<FocusSessionResponse>> resume(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {

        UUID userId = UUID.fromString(userDetails.getUsername());
        FocusSessionResponse response = sessionService.resume(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Oturum devam ettirildi.", response));
    }

    /**
     * POST /api/sessions/{id}/finish
     * Oturumu tamamlar; istatistikler güncellenir.
     */
    @PostMapping("/{id}/finish")
    public ResponseEntity<ApiResponse<FocusSessionResponse>> finish(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {

        UUID userId = UUID.fromString(userDetails.getUsername());
        FocusSessionResponse response = sessionService.finish(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Oturum tamamlandı.", response));
    }

    /**
     * POST /api/sessions/{id}/cancel
     * Oturumu iptal eder; istatistiklere yansıtılmaz.
     */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<FocusSessionResponse>> cancel(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id) {

        UUID userId = UUID.fromString(userDetails.getUsername());
        FocusSessionResponse response = sessionService.cancel(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Oturum iptal edildi.", response));
    }

    /**
     * GET /api/sessions/history?page=0&size=20
     * Kullanıcının tamamlanmış oturumlarını sayfalı döner.
     */
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<Page<FocusSessionResponse>>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        UUID userId = UUID.fromString(userDetails.getUsername());
        Pageable pageable = PageRequest.of(page, size);
        Page<FocusSessionResponse> history = sessionService.getHistory(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success("Oturum geçmişi getirildi.", history));
    }
}
