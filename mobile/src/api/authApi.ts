/**
 * Auth API — Kimlik Doğrulama İstekleri
 *
 * Backend'teki AuthController endpoint'leri ile iletişim kurar:
 * - POST /api/auth/register → Yeni kullanıcı kaydı
 * - POST /api/auth/login    → Kullanıcı girişi
 *
 * Backend'in döndüğü yanıt formatı (ApiResponse<AuthResponse>):
 * {
 *   "success": true,
 *   "message": "...",
 *   "data": {
 *     "token": "...",
 *     "userId": "...",
 *     "username": "...",
 *     "email": "...",
 *     "displayName": "..."
 *   }
 * }
 */

import api from './axios';

// ------------------------------------------------------------------
//  TypeScript Arayüzleri — Backend DTO'ları ile eşleşir
// ------------------------------------------------------------------

/** Kayıt isteği — RegisterRequest.java ile eşleşir */
export interface RegisterData {
  email: string;
  username: string;
  password: string;
  displayName?: string;
}

/** Giriş isteği — LoginRequest.java ile eşleşir */
export interface LoginData {
  email: string;
  password: string;
}

/** Auth yanıtı — AuthResponse.java ile eşleşir */
export interface AuthResponseData {
  token: string;
  userId: string;
  username: string;
  email: string;
  displayName: string;
}

/** Spring Boot ApiResponse wrapper */
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

// ------------------------------------------------------------------
//  API Fonksiyonları
// ------------------------------------------------------------------

/**
 * Yeni kullanıcı kaydı
 * POST /api/auth/register
 */
export const registerUser = async (data: RegisterData): Promise<AuthResponseData> => {
  const response = await api.post<ApiResponse<AuthResponseData>>('/auth/register', data);
  return response.data.data;
};

/**
 * Kullanıcı girişi
 * POST /api/auth/login
 */
export const loginUser = async (data: LoginData): Promise<AuthResponseData> => {
  const response = await api.post<ApiResponse<AuthResponseData>>('/auth/login', data);
  return response.data.data;
};
