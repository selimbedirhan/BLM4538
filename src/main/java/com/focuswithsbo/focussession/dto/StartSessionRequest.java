package com.focuswithsbo.focussession.dto;

import com.focuswithsbo.focussession.entity.FocusMode;

/**
 * StartSessionRequest — Oturum Başlatma İsteği DTO
 *
 * Kullanıcı bir odaklanma oturumu başlatmak istediğinde
 * istemciden gelen veriyi taşır.
 *
 * Alanlar:
 * - mode:            Çalışma modu (POMODORO, DEEP_WORK, FREE, CUSTOM)
 * - targetMinutes:   Hedeflenen süre (dakika). FREE modda null olabilir.
 * - roomId:          Opsiyonel; bir odada çalışıyorsa oda UUID'si.
 */
public record StartSessionRequest(
        FocusMode mode,
        Integer targetMinutes,
        String roomId
) {}
