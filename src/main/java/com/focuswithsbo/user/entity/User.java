package com.focuswithsbo.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * User Entity — Kullanıcı Tablosu
 *
 * "users" tablosunu temsil eder. Uygulamadaki her bir kullanıcının
 * kimlik bilgileri, profil ayarları ve toplam istatistikleri bu entity'de saklanır.
 *
 * Alanlar:
 * - id:                  Benzersiz tanımlayıcı (UUID). Veritabanı tarafından otomatik üretilir.
 * - email:               Kullanıcının e-posta adresi. Benzersiz (unique) olmalıdır.
 * - username:            Kullanıcı adı. Benzersiz olmalıdır. Profilde ve liderlik tablosunda
 *                        görünür.
 * - passwordHash:        BCrypt ile hashlenmiş şifre. Düz metin (plain text) asla saklanmaz.
 * - displayName:         Kullanıcının görünür adı (opsiyonel, sosyal etkileşimde kullanılır).
 * - avatarUrl:           Profil fotoğrafı URL'si.
 * - totalFocusMinutes:   Kullanıcının tüm zamanlar boyunca toplam odaklandığı dakika sayısı.
 * - currentStreak:       Ardışık günlük hedef tamamlama serisi (mevcut).
 * - longestStreak:       Şimdiye kadar ulaşılan en uzun seri.
 * - dailyGoalMinutes:    Kullanıcının günlük odaklanma hedefi (dakika cinsinden).
 * - createdAt:           Hesabın oluşturulma zamanı (UTC).
 * - updatedAt:           Son güncelleme zamanı (UTC).
 *
 * Lombok anotasyonları:
 * - @Getter / @Setter:     Tüm alanlar için getter ve setter metotlarını üretir.
 * - @Builder:               Builder pattern ile nesne oluşturmayı sağlar.
 * - @NoArgsConstructor:     Parametresiz yapıcı (JPA zorunluluğu).
 * - @AllArgsConstructor:    Tüm alanları alan yapıcı (Builder için gerekli).
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Builder.Default
    @Column(name = "total_focus_minutes", nullable = false)
    private Long totalFocusMinutes = 0L;

    @Builder.Default
    @Column(name = "current_streak", nullable = false)
    private Integer currentStreak = 0;

    @Builder.Default
    @Column(name = "longest_streak", nullable = false)
    private Integer longestStreak = 0;

    @Builder.Default
    @Column(name = "daily_goal_minutes", nullable = false)
    private Integer dailyGoalMinutes = 120;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Entity veritabanına ilk kez kaydedilmeden önce çalışır (INSERT).
     * Oluşturma ve güncelleme zamanlarını otomatik olarak UTC'de ayarlar.
     */
    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Entity her güncellendiğinde çalışır (UPDATE).
     * Güncelleme zamanını otomatik olarak UTC'de ayarlar.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
