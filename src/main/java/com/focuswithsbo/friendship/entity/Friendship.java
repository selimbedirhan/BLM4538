package com.focuswithsbo.friendship.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.focuswithsbo.user.entity.User;

import java.time.Instant;
import java.util.UUID;

/**
 * Friendship Entity — Arkadaşlık (Takip) Tablosu
 *
 * Kullanıcıların birbirlerini takip etme durumlarını yönetir.
 * Bu ilişki tek yönlüdür (unidirectional): A kullanıcısı B'yi takip edebilir,
 * ancak B otomatik olarak A'yı takip etmiş olmaz.
 *
 * Twitter/Instagram modeli gibi düşünülebilir:
 * - follower:   Takip eden kullanıcı
 * - following:  Takip edilen kullanıcı
 *
 * UniqueConstraint: Aynı kullanıcı aynı kişiyi birden fazla kez takip edemez.
 *
 * Alanlar:
 * - id:         Benzersiz tanımlayıcı (UUID)
 * - follower:   Takip eden kullanıcı (FK → users.id)
 * - following:  Takip edilen kullanıcı (FK → users.id)
 * - createdAt:  Takip ilişkisinin oluşturulma zamanı (UTC)
 */
@Entity
@Table(
    name = "friendships",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_friendships_follower_following",
        columnNames = {"follower_id", "following_id"}
    )
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "follower_id", nullable = false)
    private User follower;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "following_id", nullable = false)
    private User following;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}
