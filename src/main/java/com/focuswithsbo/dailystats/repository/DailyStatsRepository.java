package com.focuswithsbo.dailystats.repository;

import com.focuswithsbo.dailystats.entity.DailyStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * DailyStatsRepository — Günlük İstatistik Veritabanı Erişim Katmanı
 *
 * Timer tamamlandığında günlük istatistiği günceller.
 * Heatmap grafiği için belirli tarih aralığındaki verileri döner.
 */
@Repository
public interface DailyStatsRepository extends JpaRepository<DailyStats, UUID> {

    /**
     * Belirli bir kullanıcının belirli bir güne ait istatistiğini döner.
     * Kayıt yoksa Optional.empty() döner; servis katmanı yeni kayıt oluşturur.
     */
    Optional<DailyStats> findByUser_IdAndDate(UUID userId, LocalDate date);

    /**
     * Heatmap grafiği için kullanıcının belirli tarih aralığındaki kayıtlarını döner.
     * Hafta 8'de mobil arayüzde kullanılacak.
     */
    List<DailyStats> findByUser_IdAndDateBetweenOrderByDateAsc(
            UUID userId, LocalDate from, LocalDate to);
}
