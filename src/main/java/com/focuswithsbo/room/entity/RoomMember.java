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
 * RoomMember Entity — Oda Üyelik Tablosu (Many-to-Many İlişki)
 *
 * Hangi kullanıcının hangi odada bulunduğunu tutan ara tablodur.
 * Bu tablo, User ile Room arasındaki çoka-çok (many-to-many) ilişkiyi yönetir.
 *
 * Neden ayrı bir entity? Çünkü ilişkiye ek alanlar eklenmesi gerekir:
 * - joinedAt:    Kullanıcının odaya katıldığı tarih
 * - isFocusing:  Kullanıcının şu an odaklanma modunda olup olmadığı
 *
 * UniqueConstraint: Aynı kullanıcı aynı odaya birden fazla kez katılamaz.
 */
@Entity
@Table(
    name = "room_members",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_room_members_room_user",
        columnNames = {"room_id", "user_id"}
    )
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomMember {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    /**
     * Kullanıcının odada şu an odaklanma modunda olup olmadığını gösterir.
     * Bu bilgi, oda içindeki diğer katılımcıların avatarlarında canlı olarak
     * görüntülenir (WebSocket üzerinden güncellenir).
     */
    @Builder.Default
    @Column(name = "is_focusing", nullable = false)
    private Boolean isFocusing = false;

    @PrePersist
    protected void onCreate() {
        this.joinedAt = Instant.now();
    }
}
