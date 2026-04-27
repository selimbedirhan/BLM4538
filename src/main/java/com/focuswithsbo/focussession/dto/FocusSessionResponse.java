package com.focuswithsbo.focussession.dto;

import com.focuswithsbo.focussession.entity.FocusMode;
import com.focuswithsbo.focussession.entity.SessionStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * FocusSessionResponse — Oturum Yanıt DTO
 *
 * Timer API endpoint'lerinin istemciye döndürdüğü oturum bilgisi.
 * Entity'nin doğrudan dönülmesi yerine bu DTO kullanılır; böylece
 * API kontratı entity değişikliklerinden bağımsız kalır.
 *
 * Alanlar:
 * - id:                   Oturum UUID'si
 * - mode:                 Çalışma modu
 * - status:               Mevcut durum (RUNNING, PAUSED, COMPLETED, CANCELLED)
 * - startTime:            Oturum başlangıç zamanı (UTC)
 * - endTime:              Oturum bitiş zamanı (UTC, tamamlandıysa)
 * - accumulatedSeconds:   Birikmiş toplam süre (saniye) — duraklatma öncesi
 * - totalSeconds:         Toplam geçen süre (saniye) — finish sonrası kesin değer
 * - durationMinutes:      Toplam dakika (finish sonrası)
 */
public record FocusSessionResponse(
        UUID id,
        FocusMode mode,
        SessionStatus status,
        Instant startTime,
        Instant endTime,
        Long accumulatedSeconds,
        Long totalSeconds,
        Integer durationMinutes
) {}
