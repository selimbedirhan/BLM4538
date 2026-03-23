package com.focuswithsbo.message.repository;

import com.focuswithsbo.message.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * MessageRepository — Mesaj Veritabanı Erişim Katmanı
 *
 * Hafta 6-7'de gerçek zamanlı mesajlaşma geliştirilirken özel sorgular eklenecektir.
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, UUID> {
}
