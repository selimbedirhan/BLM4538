/**
 * Axios Instance — API İstemci Yapılandırması
 *
 * Merkezi bir Axios instance oluşturarak tüm API isteklerinin
 * aynı base URL ve header'ları kullanmasını sağlar.
 *
 * Request Interceptor: Her istekte SecureStore'dan JWT token'ı
 * alır ve Authorization header'ına ekler.
 */

import axios from 'axios';
import * as SecureStore from 'expo-secure-store';

// ------------------------------------------------------------------
//  Base URL — Spring Boot Backend
//  Geliştirme ortamında localhost:8080, Android emülatörde 10.0.2.2
// ------------------------------------------------------------------
const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// ------------------------------------------------------------------
//  Request Interceptor — JWT Token Ekleme
//  Her API isteğinden önce çalışır, SecureStore'dan token çeker
//  ve "Authorization: Bearer <token>" header'ını ekler.
// ------------------------------------------------------------------
api.interceptors.request.use(
  async (config) => {
    try {
      const token = await SecureStore.getItemAsync('authToken');
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    } catch (error) {
      console.log('Token okuma hatası:', error);
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// ------------------------------------------------------------------
//  Response Interceptor — Hata Yönetimi
//  401 (Unauthorized) hatası alırsa token'ı temizler.
// ------------------------------------------------------------------
api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response?.status === 401) {
      await SecureStore.deleteItemAsync('authToken');
    }
    return Promise.reject(error);
  }
);

export default api;
