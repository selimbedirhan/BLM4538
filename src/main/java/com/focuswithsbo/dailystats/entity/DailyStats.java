package com.focuswithsbo.dailystats.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.focuswithsbo.user.entity.User;

import java.time.LocalDate;
import java.util.UUID;

/**
 * DailyStats Entity — Günlük İstatistik Tablosu
 *
 * Hızlı erişim için kullanıcıların günlük bazda toplam çalıştıkları dakikaları
 * önceden hesaplanmış (pre-aggregated) olarak saklar.
 *
 * Bu tablo özellikle "Heatmap" (çalışma yoğunluğu) grafiği için kullanılır.
 * Her odaklanma oturumu tamamlandığında bu tablodaki ilgili günün kaydı güncellenir.
 *
 * UniqueConstraint: Her kullanıcı için her gün yalnızca bir kayıt olabilir.
 *
 * Alanlar:
 * - id:            Benzersiz tanımlayıcı (UUID)
 * - user:          İstatistiğin ait olduğu kullanıcı (FK → users.id)
 * - date:          İstatistiğin ait olduğu gün (LocalDate, saat bilgisi yok)
 * - totalMinutes:  O gün boyunca toplam odaklanılan dakika sayısı
 * - sessionCount:  O gün boyunca tamamlanan oturum sayısı
 */
@Entity
@Table(
    name = "daily_stats",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_daily_stats_user_date",
        columnNames = {"user_id", "date"}
    )
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyStats {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Builder.Default
    @Column(name = "total_minutes", nullable = false)
    private Integer totalMinutes = 0;

    @Builder.Default
    @Column(name = "session_count", nullable = false)
    private Integer sessionCount = 0;
}
