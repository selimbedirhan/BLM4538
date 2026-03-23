package com.focuswithsbo.dailystats.repository;

import com.focuswithsbo.dailystats.entity.DailyStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * DailyStatsRepository — Günlük İstatistik Veritabanı Erişim Katmanı
 *
 * Hafta 4-5'te Timer tamamlandığında güncelleme yapılacak,
 * Hafta 8'de Heatmap verisi çekilecektir.
 */
@Repository
public interface DailyStatsRepository extends JpaRepository<DailyStats, UUID> {
}
