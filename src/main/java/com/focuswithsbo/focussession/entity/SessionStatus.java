package com.focuswithsbo.focussession.entity;

/**
 * SessionStatus — Oturum Durumu Enum'u
 *
 * Bir odaklanma oturumunun yaşam döngüsündeki olası durumlarını tanımlar.
 *
 * Durumlar:
 * - ACTIVE:     Oturum şu an devam ediyor, kullanıcı çalışıyor
 * - PAUSED:     Oturum duraklatıldı, kullanıcı mola veriyor
 * - COMPLETED:  Oturum başarıyla tamamlandı, süre kaydedildi
 * - CANCELLED:  Oturum kullanıcı tarafından iptal edildi, süre kaydedilmez
 */
public enum SessionStatus {

    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED
}
