/**
 * AppNavigator — Uygulama Navigasyon Yapısı
 *
 * AuthContext'teki isAuthenticated durumuna göre
 * kullanıcıyı uygun ekranlara yönlendirir:
 *
 * - Oturum kapalı → Auth Stack (Welcome, Login, Register)
 * - Oturum açık  → Main Stack (Home)
 *
 * React Navigation Native Stack kullanılır.
 * Native Stack, platform-native navigasyon animasyonları sağlar.
 */

import React from 'react';
import { ActivityIndicator, View, StyleSheet } from 'react-native';
import { NavigationContainer } from '@react-navigation/native';
import { createNativeStackNavigator } from '@react-navigation/native-stack';
import { useAuth } from '../context/AuthContext';

// Ekranlar
import WelcomeScreen from '../screens/WelcomeScreen';
import LoginScreen from '../screens/LoginScreen';
import RegisterScreen from '../screens/RegisterScreen';
import HomeScreen from '../screens/HomeScreen';

// ------------------------------------------------------------------
//  Stack Navigator Tanımları
// ------------------------------------------------------------------

/** Auth Stack — Oturum açılmamışken gösterilen ekranlar */
const AuthStack = createNativeStackNavigator();

/** Main Stack — Oturum açıldıktan sonra gösterilen ekranlar */
const MainStack = createNativeStackNavigator();

// ------------------------------------------------------------------
//  Auth Stack Navigator
// ------------------------------------------------------------------
function AuthNavigator() {
  return (
    <AuthStack.Navigator
      screenOptions={{
        headerShown: false,             // Özel header kullanıyoruz
        animation: 'slide_from_right',  // iOS tarzı geçiş animasyonu
        contentStyle: { backgroundColor: '#0f0c29' }, // Geçiş sırasında arka plan rengi
      }}
    >
      <AuthStack.Screen name="Welcome" component={WelcomeScreen} />
      <AuthStack.Screen name="Login" component={LoginScreen} />
      <AuthStack.Screen name="Register" component={RegisterScreen} />
    </AuthStack.Navigator>
  );
}

// ------------------------------------------------------------------
//  Main Stack Navigator
// ------------------------------------------------------------------
function MainNavigator() {
  return (
    <MainStack.Navigator
      screenOptions={{
        headerShown: false,
        contentStyle: { backgroundColor: '#0f0c29' },
      }}
    >
      <MainStack.Screen name="Home" component={HomeScreen} />
    </MainStack.Navigator>
  );
}

// ------------------------------------------------------------------
//  Root Navigator — Auth durumuna göre stack seçimi
// ------------------------------------------------------------------
export default function AppNavigator() {
  const { isAuthenticated, isLoading } = useAuth();

  // Uygulama açıldığında token kontrolü yapılırken yükleniyor göster
  if (isLoading) {
    return (
      <View style={styles.loadingContainer}>
        <ActivityIndicator size="large" color="#667eea" />
      </View>
    );
  }

  return (
    <NavigationContainer>
      {isAuthenticated ? <MainNavigator /> : <AuthNavigator />}
    </NavigationContainer>
  );
}

const styles = StyleSheet.create({
  loadingContainer: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    backgroundColor: '#0f0c29',
  },
});
