package com.focuswithsbo.focussession.repository;

import com.focuswithsbo.focussession.entity.FocusSession;
import com.focuswithsbo.focussession.entity.SessionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * FocusSessionRepository — Odaklanma Oturumu Veritabanı Erişim Katmanı
 *
 * Timer modülünün gerektirdiği özel sorgular:
 * - Kullanıcının aktif/duraklatılmış oturumunu bul
 * - Tamamlanmış oturumları sayfalı getir
 */
@Repository
public interface FocusSessionRepository extends JpaRepository<FocusSession, UUID> {

    /**
     * Belirtilen kullanıcıya ait, verilen status'taki tek aktif oturumu döner.
     * Bir kullanıcının aynı anda yalnızca bir aktif oturumu olabilir.
     */
    Optional<FocusSession> findByUser_IdAndStatus(UUID userId, SessionStatus status);

    /**
     * Kullanıcının belirli bir oturumunu, oturum ID ve kullanıcı ID ile getirir.
     * Başka bir kullanıcının oturumuna erişimi önlemek için her ikisi de kontrol edilir.
     */
    Optional<FocusSession> findByIdAndUser_Id(UUID sessionId, UUID userId);

    /**
     * Kullanıcının tamamlanmış oturumlarını tarih sırasına göre sayfalı döner.
     * Mobil geçmiş ekranı ve istatistikler için kullanılır.
     */
    Page<FocusSession> findByUser_IdAndStatusOrderByStartTimeDesc(
            UUID userId, SessionStatus status, Pageable pageable);
}
