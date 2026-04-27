package com.focuswithsbo.dailystats.service;

import com.focuswithsbo.dailystats.entity.DailyStats;
import com.focuswithsbo.dailystats.repository.DailyStatsRepository;
import com.focuswithsbo.user.entity.User;
import com.focuswithsbo.user.repository.UserRepository;
import com.focuswithsbo.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DailyStatsService — Günlük İstatistik Servis Katmanı
 *
 * Her odaklanma oturumu tamamlandığında çağrılır.
 * Kullanıcının o güne ait istatistik kaydını günceller ya da yoksa oluşturur.
 *
 * Bu servis ayrıca:
 * - User.totalFocusMinutes alanını toplam bazda günceller
 * - Heatmap için DailyStats.totalMinutes alanını artırır
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DailyStatsService {

    private final DailyStatsRepository dailyStatsRepository;
    private final UserRepository userRepository;

    /**
     * Tamamlanan oturumun süresini o günün istatistiğine ekler.
     *
     * @param userId         İstatistikleri güncellenecek kullanıcı ID'si
     * @param durationSeconds Tamamlanan oturumun süresi (saniye)
     */
    @Transactional
    public void updateStats(UUID userId, long durationSeconds) {
        int durationMinutes = (int) (durationSeconds / 60);
        if (durationMinutes < 1) {
            // 1 dakikadan kısa oturumlar istatistiklere yansıtılmaz
            log.debug("Oturum süresi 1 dakikanın altında, istatistik güncellenmedi. userId={}", userId);
            return;
        }

        LocalDate today = LocalDate.now();

        // Bugüne ait istatistik kaydı varsa güncelle, yoksa oluştur
        DailyStats stats = dailyStatsRepository
                .findByUser_IdAndDate(userId, today)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("Kullanıcı bulunamadı: " + userId));
                    return DailyStats.builder()
                            .user(user)
                            .date(today)
                            .build();
                });

        stats.setTotalMinutes(stats.getTotalMinutes() + durationMinutes);
        stats.setSessionCount(stats.getSessionCount() + 1);
        dailyStatsRepository.save(stats);

        // Kullanıcının toplam odaklanma süresini de güncelle
        userRepository.findById(userId).ifPresent(user -> {
            user.setTotalFocusMinutes(user.getTotalFocusMinutes() + durationMinutes);
            userRepository.save(user);
        });

        log.info("Günlük istatistik güncellendi: userId={}, tarih={}, eklenen={} dk",
                userId, today, durationMinutes);
    }
}
