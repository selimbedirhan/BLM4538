/**
 * App.tsx — Uygulama Giriş Noktası
 *
 * Uygulamanın kök bileşenidir. Sorumlulukları:
 * 1. AuthProvider ile tüm bileşenleri saran context sağlamak
 * 2. AppNavigator ile navigasyon yapısını başlatmak
 * 3. Status bar yapılandırması
 *
 * Bileşen ağacı:
 * AuthProvider
 *   └── AppNavigator
 *         ├── [Oturum kapalı] → AuthNavigator (Welcome → Login → Register)
 *         └── [Oturum açık]   → MainNavigator (Home)
 */

import React from 'react';
import { StatusBar } from 'react-native';
import { AuthProvider } from './src/context/AuthContext';
import AppNavigator from './src/navigation/AppNavigator';

export default function App() {
  return (
    <AuthProvider>
      <StatusBar barStyle="light-content" backgroundColor="#0f0c29" />
      <AppNavigator />
    </AuthProvider>
  );
}
