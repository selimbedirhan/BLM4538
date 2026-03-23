package com.focuswithsbo.message.entity;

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

import com.focuswithsbo.room.entity.Room;
import com.focuswithsbo.user.entity.User;

import java.time.Instant;
import java.util.UUID;

/**
 * Message Entity — Oda İçi Mesaj Tablosu
 *
 * Odalar içinde atılan sohbet mesajlarını saklar. Bu mesajlar "Sessiz Sohbet"
 * (Silent Chat) konseptinin parçasıdır: push notification gönderilmez,
 * kullanıcılar yalnızca mola anlarında kontrol edebilir.
 *
 * Alanlar:
 * - id:       Benzersiz tanımlayıcı (UUID)
 * - room:     Mesajın gönderildiği oda (FK → rooms.id)
 * - sender:   Mesajı gönderen kullanıcı (FK → users.id)
 * - content:  Mesaj içeriği (maksimum 1000 karakter)
 * - sentAt:   Mesajın gönderilme zamanı (UTC)
 */
@Entity
@Table(name = "messages")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(name = "content", nullable = false, length = 1000)
    private String content;

    @Column(name = "sent_at", nullable = false, updatable = false)
    private Instant sentAt;

    @PrePersist
    protected void onCreate() {
        this.sentAt = Instant.now();
    }
}
