package com.focuswithsbo.room.entity;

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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.focuswithsbo.user.entity.User;

import java.time.Instant;
import java.util.UUID;

/**
 * Room Entity — Çalışma Odası Tablosu
 *
 * Uygulama içinde oluşturulan sanal çalışma odalarını temsil eder.
 * Kullanıcılar bu odalara katılarak birlikte (sessizce) çalışabilir.
 *
 * Alanlar:
 * - id:          Benzersiz tanımlayıcı (UUID)
 * - name:        Oda adı, kullanıcıların göreceği isim
 * - description: Oda açıklaması (opsiyonel)
 * - owner:       Odayı oluşturan kullanıcı (FK → users.id)
 * - isPrivate:   Oda gizli mi? (true: davet koduyla katılım, false: herkese açık)
 * - maxMembers:  Odaya katılabilecek maksimum kullanıcı sayısı
 * - inviteCode:  Gizli odalar için davet kodu (benzersiz)
 * - createdAt:   Odanın oluşturulma zamanı (UTC)
 */
@Entity
@Table(name = "rooms")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    /**
     * Odayı oluşturan kullanıcı (oda sahibi).
     * Her oda bir kullanıcıya aittir, ancak bir kullanıcı birden fazla oda oluşturabilir.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Builder.Default
    @Column(name = "is_private", nullable = false)
    private Boolean isPrivate = false;

    @Builder.Default
    @Column(name = "max_members", nullable = false)
    private Integer maxMembers = 10;

    @Column(name = "invite_code", unique = true, length = 20)
    private String inviteCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }
}
