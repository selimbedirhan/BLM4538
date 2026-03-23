package com.focuswithsbo.focussession.entity;

/**
 * FocusMode — Odaklanma Modu Enum'u
 *
 * Kullanıcının bir odaklanma oturumu başlatırken seçebileceği
 * çalışma modlarını tanımlar.
 *
 * Modlar:
 * - POMODORO:  25 dakika çalışma + 5 dakika mola (klasik Pomodoro tekniği)
 * - DEEP_WORK: 50 dakika çalışma + 10 dakika mola (derin iş tekniği)
 * - FREE:      Serbest kronometre, kullanıcı istediği zaman durdurabilir
 * - CUSTOM:    Kullanıcının özel olarak belirlediği bir süre
 */
public enum FocusMode {

    POMODORO,
    DEEP_WORK,
    FREE,
    CUSTOM
}
