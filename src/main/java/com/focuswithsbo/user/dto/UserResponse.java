package com.focuswithsbo.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * UserResponse — Kullanıcı Bilgileri Yanıt DTO'su
 *
 * Kullanıcı bilgilerini istemciye döndürmek için kullanılan DTO.
 * Güvenlik açısından hassas bilgiler (şifre hash'i) bu DTO'da YER ALMAZ.
 *
 * Bu DTO şu durumlarda kullanılır:
 * - GET /api/users/me     → Kendi profil bilgilerini görüntüleme
 * - GET /api/users/{id}   → Başka kullanıcının profilini görüntüleme
 * - Liderlik tablosu      → Kullanıcı bilgileri ile birlikte istatistikler
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private UUID id;
    private String email;
    private String username;
    private String displayName;
    private String avatarUrl;
    private Long totalFocusMinutes;
    private Integer currentStreak;
    private Integer longestStreak;
    private Integer dailyGoalMinutes;
    private Instant createdAt;
}
