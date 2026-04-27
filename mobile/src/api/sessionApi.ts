/**
 * sessionApi.ts — Timer (FocusSession) API Fonksiyonları
 *
 * Backend'deki /api/sessions endpoint'leriyle haberleşir.
 * 4. haftada yazılan REST API'lere karşılık gelen istemci fonksiyonları.
 */

import api from './axios';

// ─────────────────────────────────────────────────────────────────────
//  TypeScript Tipleri — Backend DTO'larıyla birebir eşleşir
// ─────────────────────────────────────────────────────────────────────

export type FocusMode = 'POMODORO' | 'DEEP_WORK' | 'FREE' | 'CUSTOM';
export type SessionStatus = 'RUNNING' | 'PAUSED' | 'COMPLETED' | 'CANCELLED';

export interface FocusSession {
  id: string;
  mode: FocusMode;
  status: SessionStatus;
  startTime: string;        // ISO 8601 UTC
  endTime: string | null;
  accumulatedSeconds: number;
  totalSeconds: number;
  durationMinutes: number | null;
}

export interface StartSessionRequest {
  mode: FocusMode;
  targetMinutes?: number;
  roomId?: string;
}

interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

// ─────────────────────────────────────────────────────────────────────
//  API Fonksiyonları
// ─────────────────────────────────────────────────────────────────────

/**
 * Yeni bir odaklanma oturumu başlatır.
 * POST /api/sessions/start
 */
export const startSession = async (request: StartSessionRequest): Promise<FocusSession> => {
  const response = await api.post<ApiResponse<FocusSession>>('/sessions/start', request);
  return response.data.data;
};

/**
 * Çalışan oturumu duraklatır.
 * POST /api/sessions/{id}/pause
 */
export const pauseSession = async (sessionId: string): Promise<FocusSession> => {
  const response = await api.post<ApiResponse<FocusSession>>(`/sessions/${sessionId}/pause`);
  return response.data.data;
};

/**
 * Duraklatılmış oturumu devam ettirir.
 * POST /api/sessions/{id}/resume
 */
export const resumeSession = async (sessionId: string): Promise<FocusSession> => {
  const response = await api.post<ApiResponse<FocusSession>>(`/sessions/${sessionId}/resume`);
  return response.data.data;
};

/**
 * Oturumu başarıyla tamamlar; istatistikler güncellenir.
 * POST /api/sessions/{id}/finish
 */
export const finishSession = async (sessionId: string): Promise<FocusSession> => {
  const response = await api.post<ApiResponse<FocusSession>>(`/sessions/${sessionId}/finish`);
  return response.data.data;
};

/**
 * Oturumu iptal eder; istatistiklere yansıtılmaz.
 * POST /api/sessions/{id}/cancel
 */
export const cancelSession = async (sessionId: string): Promise<FocusSession> => {
  const response = await api.post<ApiResponse<FocusSession>>(`/sessions/${sessionId}/cancel`);
  return response.data.data;
};
