package com.focuswithsbo.focussession.entity;

/**
 * SessionStatus — Oturum Durumu Enum'u
 *
 * Bir odaklanma oturumunun yaşam döngüsündeki olası durumlarını tanımlar.
 *
 * Durumlar:
 * - RUNNING:    Oturum şu an devam ediyor, kullanıcı aktif olarak çalışıyor
 * - PAUSED:     Oturum duraklatıldı; accumulated_seconds güncellendi
 * - COMPLETED:  Oturum başarıyla tamamlandı, istatistikler güncellendi
 * - CANCELLED:  Oturum iptal edildi, istatistiklere yansıtılmaz
 */
public enum SessionStatus {

    RUNNING,
    PAUSED,
    COMPLETED,
    CANCELLED
}
