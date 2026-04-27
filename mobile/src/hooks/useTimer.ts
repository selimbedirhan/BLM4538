/**
 * useTimer.ts — Radial Timer Custom Hook
 *
 * Timer'ın tüm state ve iş mantığını yönetir:
 *
 * - Mod seçimi (POMODORO, DEEP_WORK, FREE)
 * - Backend ile oturum başlatma / duraklatma / devam / bitirme
 * - Yerel saniye sayacı (setInterval) ile ekranda geri sayım
 * - accumulatedSeconds ile backend birikimi senkronize tutma
 * - Tamamlanınca callback tetikleme (istatistik güncelleme için)
 */

import { useState, useEffect, useRef, useCallback } from 'react';
import {
  FocusMode,
  FocusSession,
  startSession,
  pauseSession,
  resumeSession,
  finishSession,
  cancelSession,
} from '../api/sessionApi';

// ─────────────────────────────────────────────────────────────────────
//  Sabitler — Her mod için hedef dakika
// ─────────────────────────────────────────────────────────────────────

export const MODE_DURATIONS: Record<FocusMode, number> = {
  POMODORO: 25 * 60,   // 25 dakika (saniye cinsinden)
  DEEP_WORK: 50 * 60,  // 50 dakika
  FREE: 0,             // Serbest: sayaç yukarı gider
  CUSTOM: 0,           // İleride kullanıcı girer
};

// ─────────────────────────────────────────────────────────────────────
//  Hook Dönüş Tipi
// ─────────────────────────────────────────────────────────────────────

export interface UseTimerReturn {
  /** Seçili çalışma modu */
  mode: FocusMode;
  /** Mod değiştirme — yalnızca timer duruyorken çalışır */
  setMode: (mode: FocusMode) => void;
  /** Ekranda gösterilecek saniye sayısı */
  displaySeconds: number;
  /** Timer'ın mevcut durumu */
  status: 'idle' | 'running' | 'paused';
  /** Aktif backend oturumu (yoksa null) */
  session: FocusSession | null;
  /** Hata mesajı (varsa) */
  error: string | null;
  /** API çağrısı devam ediyor mu */
  isLoading: boolean;
  /** Oturum başlat */
  handleStart: () => Promise<void>;
  /** Oturumu duraklat */
  handlePause: () => Promise<void>;
  /** Oturumu devam ettir */
  handleResume: () => Promise<void>;
  /** Oturumu tamamla */
  handleFinish: () => Promise<void>;
  /** Oturumu iptal et */
  handleCancel: () => Promise<void>;
  /** İlerleme yüzdesi (0–1 arası, dairesel timer için) */
  progress: number;
}

// ─────────────────────────────────────────────────────────────────────
//  Hook
// ─────────────────────────────────────────────────────────────────────

export function useTimer(onSessionCompleted?: () => void): UseTimerReturn {
  const [mode, setModeState] = useState<FocusMode>('POMODORO');
  const [status, setStatus] = useState<'idle' | 'running' | 'paused'>('idle');
  const [session, setSession] = useState<FocusSession | null>(null);
  const [displaySeconds, setDisplaySeconds] = useState(MODE_DURATIONS['POMODORO']);
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  // Interval referansı — temizleme için
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  // Backend accumulated seconds'ı izlemek için
  const accumulatedRef = useRef(0);
  // Yerel sayacın başladığı an
  const localStartRef = useRef<number>(0);

  // ─── Interval temizleyici ────────────────────────────────────────
  const clearCountdown = useCallback(() => {
    if (intervalRef.current) {
      clearInterval(intervalRef.current);
      intervalRef.current = null;
    }
  }, []);

  // ─── Yerel geri sayım başlat ────────────────────────────────────
  const startCountdown = useCallback((accumulatedSeconds: number) => {
    accumulatedRef.current = accumulatedSeconds;
    localStartRef.current = Date.now();
    clearCountdown();

    const targetSeconds = MODE_DURATIONS[mode];

    intervalRef.current = setInterval(() => {
      const elapsed = Math.floor((Date.now() - localStartRef.current) / 1000);
      const total = accumulatedRef.current + elapsed;

      if (mode === 'FREE') {
        // Serbest mod: yukarı say
        setDisplaySeconds(total);
      } else {
        // Geri say
        const remaining = Math.max(0, targetSeconds - total);
        setDisplaySeconds(remaining);

        // Süre dolunca otomatik tamamla
        if (remaining === 0) {
          clearCountdown();
        }
      }
    }, 1000);
  }, [mode, clearCountdown]);

  // ─── Cleanup (unmount veya mod değişince) ────────────────────────
  useEffect(() => {
    return () => clearCountdown();
  }, [clearCountdown]);

  // ─── Mod Değiştirme (yalnızca idle'da) ──────────────────────────
  const setMode = useCallback((newMode: FocusMode) => {
    if (status !== 'idle') return;
    setModeState(newMode);
    setDisplaySeconds(MODE_DURATIONS[newMode]);
    setError(null);
  }, [status]);

  // ─── Hata Yardımcı ──────────────────────────────────────────────
  const handleError = (err: unknown, fallback: string) => {
    const msg = (err as any)?.response?.data?.message ?? fallback;
    setError(msg);
  };

  // ─────────────────────────────────────────────────────────────────
  //  BAŞLAT
  // ─────────────────────────────────────────────────────────────────
  const handleStart = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const newSession = await startSession({
        mode,
        targetMinutes: mode !== 'FREE' ? MODE_DURATIONS[mode] / 60 : undefined,
      });
      setSession(newSession);
      setStatus('running');
      startCountdown(0);
    } catch (err) {
      handleError(err, 'Oturum başlatılamadı.');
    } finally {
      setIsLoading(false);
    }
  }, [mode, startCountdown]);

  // ─────────────────────────────────────────────────────────────────
  //  DURAKLAT
  // ─────────────────────────────────────────────────────────────────
  const handlePause = useCallback(async () => {
    if (!session) return;
    setIsLoading(true);
    setError(null);
    try {
      const updated = await pauseSession(session.id);
      setSession(updated);
      setStatus('paused');
      clearCountdown();
      accumulatedRef.current = updated.accumulatedSeconds;
    } catch (err) {
      handleError(err, 'Oturum duraklatılamadı.');
    } finally {
      setIsLoading(false);
    }
  }, [session, clearCountdown]);

  // ─────────────────────────────────────────────────────────────────
  //  DEVAM ET
  // ─────────────────────────────────────────────────────────────────
  const handleResume = useCallback(async () => {
    if (!session) return;
    setIsLoading(true);
    setError(null);
    try {
      const updated = await resumeSession(session.id);
      setSession(updated);
      setStatus('running');
      startCountdown(updated.accumulatedSeconds);
    } catch (err) {
      handleError(err, 'Oturum devam ettirilemedi.');
    } finally {
      setIsLoading(false);
    }
  }, [session, startCountdown]);

  // ─────────────────────────────────────────────────────────────────
  //  TAMAMLA
  // ─────────────────────────────────────────────────────────────────
  const handleFinish = useCallback(async () => {
    if (!session) return;
    setIsLoading(true);
    setError(null);
    try {
      const completed = await finishSession(session.id);
      setSession(completed);
      setStatus('idle');
      clearCountdown();
      setDisplaySeconds(MODE_DURATIONS[mode]);
      onSessionCompleted?.();
    } catch (err) {
      handleError(err, 'Oturum tamamlanamadı.');
    } finally {
      setIsLoading(false);
    }
  }, [session, mode, clearCountdown, onSessionCompleted]);

  // ─────────────────────────────────────────────────────────────────
  //  İPTAL
  // ─────────────────────────────────────────────────────────────────
  const handleCancel = useCallback(async () => {
    if (!session) return;
    setIsLoading(true);
    setError(null);
    try {
      await cancelSession(session.id);
      setSession(null);
      setStatus('idle');
      clearCountdown();
      setDisplaySeconds(MODE_DURATIONS[mode]);
    } catch (err) {
      handleError(err, 'Oturum iptal edilemedi.');
    } finally {
      setIsLoading(false);
    }
  }, [session, mode, clearCountdown]);

  // ─────────────────────────────────────────────────────────────────
  //  İLERLEME YÜZDESI (dairesel timer için)
  // ─────────────────────────────────────────────────────────────────
  const progress = (() => {
    const target = MODE_DURATIONS[mode];
    if (mode === 'FREE' || target === 0) return 0;
    const elapsed = target - displaySeconds;
    return Math.min(1, Math.max(0, elapsed / target));
  })();

  return {
    mode,
    setMode,
    displaySeconds,
    status,
    session,
    error,
    isLoading,
    handleStart,
    handlePause,
    handleResume,
    handleFinish,
    handleCancel,
    progress,
  };
}
