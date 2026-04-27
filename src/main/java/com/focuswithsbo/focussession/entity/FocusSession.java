package com.focuswithsbo.focussession.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.focuswithsbo.user.entity.User;

import java.time.Instant;
import java.util.UUID;

/**
 * FocusSession Entity — Odaklanma Oturumu Tablosu
 *
 * Kullanıcıların tamamladığı her bir odaklanma oturumunun detaylarını tutar.
 * Bir kullanıcının birden fazla oturumu olabilir (ManyToOne ilişki).
 *
 * Alanlar:
 * - id:                  Benzersiz tanımlayıcı (UUID)
 * - user:                Oturumu gerçekleştiren kullanıcı (FK → users.id)
 * - startTime:           Oturumun başladığı an (UTC, sunucu zamanı)
 * - endTime:             Oturumun bittiği an (UTC)
 * - durationMinutes:     Toplam odaklanma süresi (dakika). Oturum bitince hesaplanır.
 * - mode:                Çalışma modu (POMODORO, DEEP_WORK, FREE, CUSTOM)
 * - status:              Oturum durumu (RUNNING, PAUSED, COMPLETED, CANCELLED)
 * - roomId:              Eğer bir odada çalışıyorsa, oda ID'si (opsiyonel)
 * - pausedAt:            Oturumun en son duraklatıldığı an
 * - accumulatedSeconds:  Duraklatmaları önceki toplam geçen süre (saniye)
 */
@Entity
@Table(name = "focus_sessions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FocusSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * Bu oturumu gerçekleştiren kullanıcı.
     * FetchType.LAZY: Kullanıcı bilgisi yalnızca gerektiğinde veritabanından çekilir.
     * Bu, gereksiz veritabanı sorgularını önler ve performansı artırır.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time")
    private Instant endTime;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode", nullable = false, length = 20)
    private FocusMode mode;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SessionStatus status = SessionStatus.RUNNING;

    @Column(name = "room_id")
    private UUID roomId;

    /**
     * En son duraklatılma anı. Oturum PAUSED durumuna alındığında set edilir.
     * Oturum devam ettirildiğinde (resume) sıfırlanır.
     */
    @Column(name = "paused_at")
    private Instant pausedAt;

    /**
     * Duraklatılmadan önceki toplam geçen süre (saniye).
     * Her pause işleminde önceki birikim + yeni geçen süre eklenir.
     * finish() sırasında buradaki değer + son start'tan itibaren geçen süre = toplam.
     */
    @Builder.Default
    @Column(name = "accumulated_seconds", nullable = false)
    private Long accumulatedSeconds = 0L;
}
