package com.focuswithsbo.focussession.repository;

import com.focuswithsbo.focussession.entity.FocusSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * FocusSessionRepository — Odaklanma Oturumu Veritabanı Erişim Katmanı
 *
 * Odaklanma oturumlarına yönelik veritabanı işlemlerini yönetir.
 * Hafta 4'te Timer API'leri geliştirilirken daha fazla özel sorgu eklenecektir.
 */
@Repository
public interface FocusSessionRepository extends JpaRepository<FocusSession, UUID> {
}
