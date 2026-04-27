/**
 * AppNavigator — Uygulama Navigasyon Yapısı
 *
 * AuthContext'teki isAuthenticated durumuna göre
 * kullanıcıyı uygun ekranlara yönlendirir:
 *
 * - Oturum kapalı → Auth Stack (Welcome, Login, Register)
 * - Oturum açık  → Main Stack (Home, Timer)
 *
 * React Navigation Native Stack kullanılır.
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
import TimerScreen from '../screens/TimerScreen';

// ─────────────────────────────────────────────────────────────────────
//  Tip Tanımları — Navigation prop'larında kullanılır
// ─────────────────────────────────────────────────────────────────────

export type AuthStackParamList = {
  Welcome: undefined;
  Login: undefined;
  Register: undefined;
};

export type MainStackParamList = {
  Home: undefined;
  Timer: undefined;
};

// ─────────────────────────────────────────────────────────────────────
//  Stack Navigator'lar
// ─────────────────────────────────────────────────────────────────────

const AuthStack = createNativeStackNavigator<AuthStackParamList>();
const MainStack = createNativeStackNavigator<MainStackParamList>();

// ─────────────────────────────────────────────────────────────────────
//  Auth Stack Navigator
// ─────────────────────────────────────────────────────────────────────
function AuthNavigator() {
  return (
    <AuthStack.Navigator
      screenOptions={{
        headerShown: false,
        animation: 'slide_from_right',
        contentStyle: { backgroundColor: '#0f0c29' },
      }}
    >
      <AuthStack.Screen name="Welcome" component={WelcomeScreen} />
      <AuthStack.Screen name="Login" component={LoginScreen} />
      <AuthStack.Screen name="Register" component={RegisterScreen} />
    </AuthStack.Navigator>
  );
}

// ─────────────────────────────────────────────────────────────────────
//  Main Stack Navigator
// ─────────────────────────────────────────────────────────────────────
function MainNavigator() {
  return (
    <MainStack.Navigator
      screenOptions={{
        headerShown: false,
        contentStyle: { backgroundColor: '#0f0c29' },
        animation: 'slide_from_right',
      }}
    >
      <MainStack.Screen name="Home" component={HomeScreen} />
      <MainStack.Screen
        name="Timer"
        component={TimerScreen}
        options={{
          // Timer ekranında geri butonu göster
          headerShown: true,
          headerTitle: 'Zamanlayıcı',
          headerStyle: { backgroundColor: '#0f0c29' },
          headerTintColor: '#667eea',
          headerTitleStyle: { color: '#fff', fontWeight: '700' },
        }}
      />
    </MainStack.Navigator>
  );
}

// ─────────────────────────────────────────────────────────────────────
//  Root Navigator
// ─────────────────────────────────────────────────────────────────────
export default function AppNavigator() {
  const { isAuthenticated, isLoading } = useAuth();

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
